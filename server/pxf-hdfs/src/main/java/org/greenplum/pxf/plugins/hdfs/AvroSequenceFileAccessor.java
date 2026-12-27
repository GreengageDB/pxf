package org.greenplum.pxf.plugins.hdfs;

import org.apache.avro.Schema;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.hadoop.io.AvroSequenceFile;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.BytesWritable;
import org.apache.hadoop.io.DataOutputBuffer;
import org.apache.hadoop.io.SequenceFile;
import org.apache.hadoop.io.Text;
import org.greenplum.pxf.api.OneRow;
import org.greenplum.pxf.api.error.PxfRuntimeException;
import org.greenplum.pxf.api.model.RequestContext;
import org.greenplum.pxf.api.utilities.SpringContext;
import org.greenplum.pxf.plugins.hdfs.avro.AvroUtilities;

import java.io.IOException;

/**
 * Accessor for Avro records stored in SequenceFiles, used by the {@code *:AvroSequenceFile} profiles.
 */
public class AvroSequenceFileAccessor extends SequenceFileAccessor {

    private static final String SCHEMA_OPTION = "SCHEMA";

    private final AvroUtilities avroUtilities;
    private final DataOutputBuffer buffer = new DataOutputBuffer();
    private final BytesWritable bytesWritable = new BytesWritable();
    private Schema schema;
    private DatumWriter<GenericRecord> datumWriter;
    private BinaryEncoder encoder;

    public AvroSequenceFileAccessor() {
        this(SpringContext.getBean(AvroUtilities.class));
    }

    AvroSequenceFileAccessor(AvroUtilities avroUtilities) {
        this.avroUtilities = avroUtilities;
    }

    @Override
    public void afterPropertiesSet() {
        super.afterPropertiesSet();
        // Put the schema into the context here, not in openForRead().
        // AvroResolver obtains the schema in its own afterPropertiesSet(), which is called before openForRead().
        if (context.getRequestType() == RequestContext.RequestType.READ_BRIDGE
                && context.getOption(SCHEMA_OPTION) == null
                && context.getMetadata() == null
        ) {
            Schema fileSchema = readSchemaFromMetadata(fileSplit.getPath());
            if (fileSchema != null) {
                context.setMetadata(fileSchema);
            }
        }
    }

    @Override
    public boolean openForWrite() throws Exception {
        schema = avroUtilities.obtainSchema(context, hcfsType);
        datumWriter = new GenericDatumWriter<>(schema);
        encoder = EncoderFactory.get().binaryEncoder(buffer, null);
        return super.openForWrite();
    }

    /**
     * Serializes the {@link GenericRecord} into Avro binary and writes it as a {@link BytesWritable} value.
     */
    @Override
    public boolean writeNextObject(OneRow onerow) throws IOException {
        buffer.reset();
        datumWriter.write((GenericRecord) onerow.getData(), encoder);
        encoder.flush();
        bytesWritable.set(buffer.getData(), 0, buffer.getLength());
        return super.writeNextObject(new OneRow(onerow.getKey(), bytesWritable));
    }

    @Override
    protected SequenceFile.Metadata getWriterMetadata() {
        SequenceFile.Metadata metadata = new SequenceFile.Metadata();
        metadata.set(AvroSequenceFile.METADATA_FIELD_VALUE_SCHEMA, new Text(schema.toString()));
        return metadata;
    }

    private Schema readSchemaFromMetadata(Path path) {
        try (SequenceFile.Reader reader = new SequenceFile.Reader(jobConf, SequenceFile.Reader.file(path))) {
            Text schemaJson = reader.getMetadata().get(AvroSequenceFile.METADATA_FIELD_VALUE_SCHEMA);
            return schemaJson == null ? null : new Schema.Parser().parse(schemaJson.toString());
        } catch (IOException e) {
            throw new PxfRuntimeException(String.format("Failed to read the AvroSequenceFile schema from the metadata of '%s'", path), e);
        }
    }
}
