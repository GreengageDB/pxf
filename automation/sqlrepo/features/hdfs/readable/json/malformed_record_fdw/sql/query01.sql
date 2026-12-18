-- Normalize the per-run HDFS directory and record number, not the error message.
-- start_matchsubs
-- m/^CONTEXT:.* of .*\/tweets-broken[.]json$/
-- s/, (record|line) [0-9]+ of .*\/tweets-broken[.]json$/, line N of tweets-broken.json/
-- end_matchsubs

SELECT *
FROM jsontest_malformed_record
ORDER BY id;

SELECT *
FROM jsontest_malformed_record
WHERE id IS NULL
ORDER BY id;

SELECT *
FROM jsontest_malformed_record_filefrag
ORDER BY id;

SELECT *
FROM jsontest_malformed_record_filefrag
WHERE id IS NULL
ORDER BY id;
