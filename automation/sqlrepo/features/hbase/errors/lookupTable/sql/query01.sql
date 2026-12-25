-- Normalize the error context and omit the PXF log hint, which differs by execution path.
-- start_matchsubs
-- m/^HINT:  Check the PXF logs located in the '.*' directory on host '.*' or 'set client_min_messages=LOG' for additional details\.$/
-- s/^HINT:.*$//
-- m/^CONTEXT:  (External|Foreign) table pxf_hbase_table(, (file|resource) hbase_table)?$/
-- s/^CONTEXT:  (External|Foreign) table pxf_hbase_table(, (file|resource) hbase_table)?$/CONTEXT:  External table pxf_hbase_table, file hbase_table/
-- end_matchsubs


-- @description query01 for PXF HBase negative test - lookup table

-- start_matchsubs
--
-- # create a match/subs
--
-- m/   Description  .*/
-- s/   Description  .*/DESCRIPTION/
--
-- m/DETAIL/
-- s/DETAIL/CONTEXT/
--
-- end_matchsubs
SELECT * from pxf_hbase_table ORDER BY recordkey;

SELECT COUNT(*) FROM pxf_hbase_full_names;
