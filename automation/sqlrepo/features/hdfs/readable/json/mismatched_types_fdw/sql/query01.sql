-- Normalize the per-run HDFS directory and record number, not the error message.
-- start_matchsubs
-- m/^CONTEXT:.* of .*\/supported_primitive_mismatched_types[.]json$/
-- s/, (record|line) [0-9]+ of .*\/supported_primitive_mismatched_types[.]json$/, line N of supported_primitive_mismatched_types.json/
-- end_matchsubs

SELECT *
FROM jsontest_mismatched_types
ORDER BY type_int;
