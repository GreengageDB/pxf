-- @description query01 for PXF HDFS Writable AvroSequenceFile, primitive types read back without user-provided schema

-- start_matchsubs
--
-- # create a match/subs
--
-- end_matchsubs
SELECT * from avro_seq_primitives_readable ORDER BY type_int;
