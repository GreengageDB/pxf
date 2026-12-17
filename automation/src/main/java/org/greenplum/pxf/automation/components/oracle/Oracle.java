package org.greenplum.pxf.automation.components.oracle;

import org.greenplum.pxf.automation.components.common.DbSystemObject;
import org.greenplum.pxf.automation.structures.tables.basic.Table;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Oracle System Object
 */
public class Oracle extends DbSystemObject {

    private String password;

    public Oracle() {
    }

    public Oracle(boolean silenceReport) {
        super(silenceReport);
    }

    public String getPassword() {
        return password;
    }

    public String getDriver() {
        return driver;
    }

    /** Opens an independent Oracle session for a caller-managed transaction. */
    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(address);
    }

    @Override
    public void init() throws Exception {
        super.init();

        password = this.getProperty("password");
        if (userName == null) {
            userName = System.getProperty("user.name");
        }
        driver = "oracle.jdbc.driver.OracleDriver";
        address = "jdbc:oracle:thin:" + userName + "/" + password + "@" + host + ":" + port + "/ORCL";

        connect();
    }

    @Override
    public void createDataBase(String schemaName, boolean ignoreFail, String encoding, String localeCollate, String localeCollateType) {
    }

    @Override
    public void dropTable(Table table, boolean cascade) throws Exception {
        String queryDropTable = "DROP TABLE " + table.getSchema() + "." + table.getName();
        runQuery(queryDropTable, true, false);
    }

    @Override
    public boolean checkTableExists(Table table) throws Exception {
        DatabaseMetaData metaData = dbConnection.getMetaData();
        String tableName = "";
        if (table != null) {
            tableName = table.getName().toUpperCase();
        }
        ResultSet res = metaData.getTables(null, null, "%" + tableName, new String[]{"TABLE"});
        return res.next();
    }
}
