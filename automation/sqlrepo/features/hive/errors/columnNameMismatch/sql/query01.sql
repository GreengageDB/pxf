--- @description query01 for PXF hive column count mismatch

-- start_matchsubs
--
-- # create a match/subs
--
-- m/   description   .*/
-- s/description   .*/description   DESCRIPTION/
--
-- m/Check the PXF logs located in the .*/
-- s/Check the PXF logs located in the .*/Check the PXF logs/
--
-- m/DETAIL/
-- s/DETAIL/CONTEXT/
--
-- m/(CONTEXT:  External table pxf_hive_small_data), file hive_small_data/
-- s/(CONTEXT:  External table pxf_hive_small_data), file hive_small_data/$1/
--
-- end_matchsubs
SELECT * from pxf_hive_small_data ORDER BY t1;