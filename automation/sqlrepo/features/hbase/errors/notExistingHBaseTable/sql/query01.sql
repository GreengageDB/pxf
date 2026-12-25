-- Normalize the error context and omit the PXF log hint, which differs by execution path.
-- start_matchsubs
-- m/^HINT:  Check the PXF logs located in the '.*' directory on host '.*' or 'set client_min_messages=LOG' for additional details\.$/
-- s/^HINT:.*$//
-- m/^CONTEXT:  (External|Foreign) table pxf_not_existing_hbase_table(, (file|resource) dummy)?$/
-- s/^CONTEXT:  (External|Foreign) table pxf_not_existing_hbase_table(, (file|resource) dummy)?$/CONTEXT:  External table pxf_not_existing_hbase_table, file dummy/
-- end_matchsubs


-- @description query01 for PXF HBase not existing HBase table

-- start_matchsubs
--
-- # create a match/subs
--
-- m/DETAIL/
-- s/DETAIL/CONTEXT/
--
-- end_matchsubs
SELECT * from pxf_not_existing_hbase_table ORDER BY recordkey;
