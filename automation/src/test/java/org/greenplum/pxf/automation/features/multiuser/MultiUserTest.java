package org.greenplum.pxf.automation.features.multiuser;

import annotations.WorksWithFDW;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import org.greenplum.pxf.automation.components.gpdb.Gpdb;
import org.greenplum.pxf.automation.features.BaseFeature;
import org.greenplum.pxf.automation.structures.tables.basic.Table;
import org.greenplum.pxf.automation.structures.tables.pxf.ExternalTable;
import org.greenplum.pxf.automation.structures.tables.utils.TableFactory;
import org.greenplum.pxf.automation.utils.system.FDWUtils;
import org.testng.annotations.Test;

import java.io.File;

@WorksWithFDW
@Feature("Multiple users")
public class MultiUserTest extends BaseFeature {

    private static final String GPDB_PXF_AUTOMATION_DB_JDBC = "jdbc:postgresql://";
    private static final String[] TYPES_TABLE_FIELDS = new String[]{
            "t1    text",
            "t2    text",
            "num1  int",
            "dub1  double precision",
            "dec1  numeric",
            "tm    timestamp",
            "r     real",
            "bg    bigint",
            "b     boolean",
            "tn    smallint",
            "sml   smallint",
            "dt    date",
            "vc1   varchar(5)",
            "c1    char(3)",
            "bin   bytea",
            "u     uuid"
    };
    private static final String gpdbTypesDataFileName = "gpdb_types.txt";
    private static final String gpdbTypesExDataFileName = "gpdb_types_ex.txt";
    private Table gpdbNativeTable;

    @Override
    protected void beforeClass() throws Exception {
        prepareData();
    }

    @Override
    protected void beforeMethod() throws Exception {
        dropTestUser();
        createTestUser();
    }

    @Override
    protected void afterMethod() throws Exception {
        dropTestUser();
    }

    @Step("Prepare data")
    protected void prepareData() throws Exception {
        //CustomAutomationLogger.revertStdoutStream();
        prepareNative();
        prepareReadable();
    }

    @Step("Prepare native tables with different users")
    private void prepareNative() throws Exception {
        gpdbNativeTable = new Table("gpdb_table", TYPES_TABLE_FIELDS);
        gpdbNativeTable.setDistributionFields(new String[]{"t1"});

        // create a native table (used by default user)
        gpdb.createTableAndVerify(gpdbNativeTable);
        gpdb.copyFromFile(gpdbNativeTable, new File(localDataResourcesFolder
                + "/gpdb/" + gpdbTypesDataFileName), "E'\\t'", "E'\\\\N'", true);

        // create a native table in another database (will be used by testuser)
        Gpdb gpdbEx = new Gpdb();
        gpdbEx.setDb("template1");
        gpdbEx.setHost(gpdb.getHost());
        gpdbEx.setMasterHost(gpdb.getMasterHost());
        gpdbEx.init();
        gpdbEx.createTableAndVerify(gpdbNativeTable);
        gpdbEx.copyFromFile(gpdbNativeTable, new File(localDataResourcesFolder
                + "/gpdb/" + gpdbTypesExDataFileName), "E'\\t'", "E'\\\\N'", true);
        gpdbEx.close();
    }

    @Step("Prepare readable tables")
    private void prepareReadable() throws Exception {
        ExternalTable pxfJdbcReadable = TableFactory.getPxfJdbcReadableTable(
                "pxf_jdbc_readable",
                TYPES_TABLE_FIELDS,
                gpdbNativeTable.getName(),
                "database");
        pxfJdbcReadable.setHost(pxfHost);
        pxfJdbcReadable.setPort(pxfPort);
        gpdb.createTableAndVerify(pxfJdbcReadable);

        ExternalTable pxfJdbcReadableOverrideDDL = TableFactory.getPxfJdbcReadableTable(
                "pxf_jdbc_readable_overrideddl",
                TYPES_TABLE_FIELDS,
                gpdbNativeTable.getName(),
                GPDB_PXF_AUTOMATION_DB_JDBC + gpdb.getMasterHost() + ":" + gpdb.getPort() + "/pxfautomation",
                "database");
        pxfJdbcReadableOverrideDDL.setHost(pxfHost);
        pxfJdbcReadableOverrideDDL.setPort(pxfPort);
        gpdb.createTableAndVerify(pxfJdbcReadableOverrideDDL);
    }

    private void dropTestUser() throws Exception {
        if (FDWUtils.useFDW) {
            gpdb.runQuery("DROP USER MAPPING IF EXISTS FOR testuser SERVER database_jdbc", true, false);
        }
        gpdb.runQuery("DROP ROLE IF EXISTS testuser", true, false);
    }

    private void createTestUser() throws Exception {
        gpdb.runQuery("CREATE ROLE testuser LOGIN", true, false);
        if (FDWUtils.useFDW) {
            gpdb.runQuery("CREATE USER MAPPING FOR testuser SERVER database_jdbc");
        }
    }

    @Test(groups = {"features", "gpdb", "security"})
    public void testUsers() throws Exception {
        runSqlTest("features/multi_user");
    }
}
