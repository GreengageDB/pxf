-- @description query01 for PXF HDFS Writable AvroSequenceFile, bytea values of decreasing length

-- start_matchsubs
--
-- # create a match/subs
--
-- end_matchsubs
SET bytea_output=escape;
SELECT id, payload, length(payload) FROM avro_seq_bytea_readable ORDER BY id;
