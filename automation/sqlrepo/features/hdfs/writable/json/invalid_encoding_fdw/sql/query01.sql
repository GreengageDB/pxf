-- @description Reject writes to a JSON foreign table with a non-UTF8 encoding

INSERT INTO pxf_invalid_encoding_json_write SELECT * FROM gpdb_primitive_types;