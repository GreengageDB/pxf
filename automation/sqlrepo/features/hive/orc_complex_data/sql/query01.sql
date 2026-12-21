-- @description query01 for Hive ORC complex data set
SELECT * FROM pxf_hive_orc_complex_data ORDER BY col1;
-- col2 is not projected
SELECT col1, col3 FROM pxf_hive_orc_complex_data WHERE col1 = 2;
