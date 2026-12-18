-- @description query01 for PXF test json - writable table
-- start_matchsubs
-- m/^WARNING:\s+skipping "mysql_json_write_ext_table" --- cannot analyze this foreign table\s*$/
-- s/.*//
-- end_matchsubs
INSERT INTO mysql_json_write_ext_table SELECT * FROM json_source_table;
