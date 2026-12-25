-- @description query01 for PXF test back-pressure with the parameter BATCH_TIMEOUT = 120
-- start_matchsubs
-- m/WARNING:\s+skipping "jdbc_bp_write_batch_timeout_success" --- cannot analyze this foreign table\s*$/
-- s/.*//
-- end_matchsubs
INSERT INTO jdbc_bp_write_batch_timeout_success SELECT * FROM gp_source_table;
