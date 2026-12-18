-- @description query01 for PXF to check wrong encrypted password
-- start_matchsubs
-- m/^CONTEXT:\s+(?:Foreign|External) table encryption_ext_table, (?:resource|file) encryption_source_table\s*$/
-- s/^CONTEXT:.*$/CONTEXT:  External table encryption_ext_table/
-- end_matchsubs

SELECT * FROM encryption_ext_table ORDER BY 1;
