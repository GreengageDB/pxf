-- Normalize the error context and omit the external-table-only PXF log hint.
-- start_matchsubs
-- m/^HINT:  Check the PXF logs located in the '.*' directory on host '.*' or 'set client_min_messages=LOG' for additional details\.$/
-- s/^HINT:.*$//
-- m/^CONTEXT:  (External|Foreign) table pxf_hbase_different_columns_names(, (file|resource) hbase_table)?$/
-- s/^CONTEXT:  (External|Foreign) table pxf_hbase_different_columns_names(, (file|resource) hbase_table)?$/CONTEXT:  External table pxf_hbase_different_columns_names/
-- end_matchsubs


-- @description query01 for PXF HBase different columns name case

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
SELECT * from pxf_hbase_different_columns_names ORDER BY recordkey;
