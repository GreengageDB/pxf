-- @description query01 for PXF Hive default analyze cases

-- start_matchsubs
-- m/^ *[0-9]+ *\| *[0-9]+ *$/
-- s/^ *[0-9]+ *\| *[0-9]+ *$/PAGES | TUPLES/
-- end_matchsubs

SELECT relpages, reltuples FROM pg_class  WHERE relname = 'pxf_hive_small_data';
