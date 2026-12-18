-- @description query01 for JDBC Hive writing
-- start_matchsubs
-- m/^WARNING:\s+skipping "pxf_jdbc_hive_writable" --- cannot analyze this foreign table\s*$/
-- s/.*//
-- end_matchsubs
SELECT * FROM pxf_jdbc_hive_readable ORDER BY t1;
INSERT INTO pxf_jdbc_hive_writable SELECT * FROM jdbc_write_hive_supported_types;
SELECT * FROM jdbc_write_hive_supported_types ORDER BY t1;
SELECT * FROM pxf_jdbc_hive_readable ORDER BY t1;