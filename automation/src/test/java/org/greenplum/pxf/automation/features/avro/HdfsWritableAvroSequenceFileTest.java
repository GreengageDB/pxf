package org.greenplum.pxf.automation.features.avro;

import annotations.WorksWithFDW;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import org.apache.avro.Schema;
import org.greenplum.pxf.automation.features.BaseWritableFeature;
import org.greenplum.pxf.automation.structures.tables.basic.Table;
import org.greenplum.pxf.automation.structures.tables.utils.TableFactory;
import org.greenplum.pxf.automation.utils.system.ProtocolUtils;
import org.testng.annotations.Test;

import java.io.File;
import java.util.Objects;

/**
 * Collection of test cases for PXF ability to write Avro records to SequenceFiles with the
 * AvroSequenceFile profiles and to read them back.
 */
@WorksWithFDW
@Feature("Write Avro to SequenceFile on HDFS")
public class HdfsWritableAvroSequenceFileTest extends BaseWritableFeature {

    private static final Integer NUM_RETRIES = 5;

    private static final String[] PRIMITIVE_WRITABLE_TABLE_COLS = new String[]{
            "type_int         int",
            "type_smallint    smallint",
            "type_long        bigint",
            "type_float       real",
            "type_double      float8",
            "type_string      text",
            "type_bytes       bytea",
            "type_boolean     bool",
            "type_char        character(20)",
            "type_varchar     varchar(32)"
    };

    private static final String[] PRIMITIVE_READABLE_TABLE_COLS = new String[]{
            "type_int         int",
            "type_smallint    int",
            "type_long        bigint",
            "type_float       real",
            "type_double      float8",
            "type_string      text",
            "type_bytes       bytea",
            "type_boolean     bool",
            "type_char        character(20)",
            "type_varchar     varchar(32)"
    };
    private static final String[] BYTEA_TABLE_COLS = new String[]{
            "distr    int",
            "id       int",
            "payload  bytea"
    };

    private static final String PRIMITIVE_TABLE_NAME = "avro_seq_primitives";

    private String resourcePath;
    private String fullTestPath;

    @Override
    public void beforeClass() throws Exception {
        super.beforeClass();
        // path for storing data on HDFS (for processing by PXF)
        hdfsWritePath = hdfs.getWorkingDirectory() + "/writableAvroSequenceFile/";
        String absolutePath = Objects.requireNonNull(getClass().getClassLoader().getResource("data")).getPath();
        resourcePath = absolutePath + "/avro/";
    }

    /**
     * Write without a user-provided schema: PXF generates the schema from the table and stores it in the
     * metadata of the files, so they are read back without a user-provided schema too.
     */
    @Test(groups = {"features", "gpdb", "hcfs", "security"})
    public void generateSchemaPrimitive() throws Exception {
        fullTestPath = hdfsWritePath + "generate_schema_primitive_types";
        prepareWritableExternalTable("avro_seq_primitive_generate_schema", PRIMITIVE_WRITABLE_TABLE_COLS, fullTestPath);
        gpdb.createTableAndVerify(writableExTable);

        prepareReadableExternalTable(PRIMITIVE_TABLE_NAME, PRIMITIVE_READABLE_TABLE_COLS, fullTestPath);
        gpdb.createTableAndVerify(readableExTable);

        attemptInsert(() -> insertPrimitives(writableExTable), fullTestPath, NUM_RETRIES);

        runSqlTest("features/hdfs/writable/avro/avro_in_sequence_primitives");
    }

    @Test(groups = {"features", "gpdb", "hcfs", "security"})
    public void generateSchemaPrimitiveWithBlockCompression() throws Exception {
        fullTestPath = hdfsWritePath + "generate_schema_primitive_types_block_compression";
        prepareWritableExternalTable("avro_seq_primitive_block_compression", PRIMITIVE_WRITABLE_TABLE_COLS, fullTestPath);
        writableExTable.setUserParameters(new String[]{"COMPRESSION_CODEC=bzip2", "COMPRESSION_TYPE=BLOCK"});
        gpdb.createTableAndVerify(writableExTable);

        prepareReadableExternalTable(PRIMITIVE_TABLE_NAME, PRIMITIVE_READABLE_TABLE_COLS, fullTestPath);
        gpdb.createTableAndVerify(readableExTable);

        attemptInsert(() -> insertPrimitives(writableExTable), fullTestPath, NUM_RETRIES);

        runSqlTest("features/hdfs/writable/avro/avro_in_sequence_primitives");
    }

    /**
     * Write with a user-provided schema on HCFS: that schema is stored in the metadata of the files,
     * and they are read back without a user-provided schema.
     */
    @Test(groups = {"features", "gpdb", "hcfs", "security"})
    public void userProvidedSchemaFileOnHcfsPrimitive() throws Exception {
        fullTestPath = hdfsWritePath + "primitive_user_provided_schema_on_hcfs";
        prepareWritableExternalTable("avro_seq_primitive_user_provided_schema", PRIMITIVE_WRITABLE_TABLE_COLS, fullTestPath);
        String schemaPath = hdfsWritePath + "schema/primitives_no_union.avsc";
        hdfs.copyFromLocal(resourcePath + "primitives_no_union.avsc", schemaPath);
        writableExTable.setExternalDataSchema("/" + schemaPath);
        gpdb.createTableAndVerify(writableExTable);

        prepareReadableExternalTable(PRIMITIVE_TABLE_NAME, PRIMITIVE_READABLE_TABLE_COLS, fullTestPath);
        gpdb.createTableAndVerify(readableExTable);

        attemptInsert(() -> insertPrimitives(writableExTable), fullTestPath, NUM_RETRIES);

        Schema userSchema = new Schema.Parser().parse(new File(resourcePath + "primitives_no_union.avsc"));
        runSqlTest("features/hdfs/writable/avro/avro_in_sequence_primitives");
    }

    /**
     * Every next bytea value in a file is shorter than the previous one: reading must not return
     * the bytes left from the previous values.
     */
    @Test(groups = {"features", "gpdb", "hcfs", "security"})
    public void byteaValuesOfDecreasingLength() throws Exception {
        fullTestPath = hdfsWritePath + "bytea_decreasing_length";
        prepareWritableExternalTable("avro_seq_bytea", BYTEA_TABLE_COLS, fullTestPath);
        writableExTable.setDistributionFields(new String[]{"distr"}); // all raws have to be written on the same segId
        gpdb.createTableAndVerify(writableExTable);

        prepareReadableExternalTable("avro_seq_bytea", BYTEA_TABLE_COLS, fullTestPath);
        gpdb.createTableAndVerify(readableExTable);

        attemptInsert(() -> insertByteaOfDecreasingLength(writableExTable), fullTestPath, NUM_RETRIES);

        runSqlTest("features/hdfs/writable/avro/avro_in_sequence_bytea");
    }

    @Override
    protected void afterMethod() throws Exception {
        if (ProtocolUtils.getPxfTestKeepData().equals("true")) {
            return;
        }
        super.afterMethod();
    }

    @Step("Insert primitive types")
    private void insertPrimitives(Table exTable) throws Exception {
        gpdb.copyData("generate_series(1, 100) s(i)", exTable, new String[]{
                "i",                                             // type_int
                "i",                                             // type_smallint
                "i*100000000000",                                // type_long
                "i+1.0001",                                      // type_float
                "i*100000.0001",                                 // type_double
                "'row_' || i::varchar(255)",                     // type_string
                "('bytes for ' || i::varchar(255))::bytea",      // type_bytes
                "CASE WHEN (i%2) = 0 THEN TRUE ELSE FALSE END",  // type_boolean
                "'character row ' || i::char(3)",                // type_character
                "'character varying row ' || i::varchar(3)"      // type_varchar
        });
    }

    @Step("Insert bytea values of decreasing length")
    private void insertByteaOfDecreasingLength(Table exTable) throws Exception {
        gpdb.insertData("1, 1, 'longstring'::bytea), (1, 2, 'string'::bytea), (1, 3, 'str'::bytea)", writableExTable);
    }

    @Step("Prepare writable external table")
    private void prepareWritableExternalTable(String name, String[] fields, String path) {
        writableExTable = TableFactory.getPxfHcfsWritableTable(name + "_writable",
                fields, path, hdfs.getBasePath(), "AvroSequenceFile");
    }

    @Step("Prepare readable external table")
    private void prepareReadableExternalTable(String name, String[] fields, String path) {
        readableExTable = TableFactory.getPxfHcfsReadableTable(name + "_readable",
                fields, path, hdfs.getBasePath(), "AvroSequenceFile");
    }
}
