-- @description query01 for PXF test back-pressure with POOL_SIZE = 1
-- start_matchsubs
-- m/WARNING:\s+skipping "jdbc_bp_write_pool_size_1" --- cannot analyze this foreign table\s*$/
-- s/.*//
-- end_matchsubs
INSERT INTO jdbc_bp_write_pool_size_1 SELECT * FROM gp_source_table LIMIT 1000000;
