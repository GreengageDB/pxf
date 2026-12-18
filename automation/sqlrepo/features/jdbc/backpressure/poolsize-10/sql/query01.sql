-- @description query01 for PXF test back-pressure with POOL_SIZE = 10
-- start_matchsubs
-- m/WARNING:\s+skipping "jdbc_bp_write_pool_size_10" --- cannot analyze this foreign table\s*$/
-- s/.*//
-- end_matchsubs
INSERT INTO jdbc_bp_write_pool_size_10 SELECT * FROM gp_source_table LIMIT 3000000;
