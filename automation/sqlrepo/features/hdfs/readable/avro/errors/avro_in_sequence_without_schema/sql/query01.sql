-- @description query01 for PXF HDFS Readable AvroSequenceFile without the schema in the file metadata and without user-provided schema

-- start_matchsubs
--
-- # create a match/subs
--
-- m/ +Failed to obtain Avro schema from '.*avro_in_sequence_arrays.tbl'/
-- s/ +Failed to obtain Avro schema from '.*avro_in_sequence_arrays.tbl'/ Failed to obtain Avro schema from 'avro_in_sequence_arrays.tbl'/
--
-- m/(E|e)xception (r|R)eport +(m|M)essage/
-- s/(E|e)xception (r|R)eport +(m|M)essage/exception report message/
--
-- m/, file .*/
-- s/, file .*//
--
-- end_matchsubs
SELECT * from avro_in_seq_without_schema;
