SELECT *
FROM jsontest_malformed_record_with_reject_limit
ORDER BY id;

SELECT split_part(errmsg, chr(10), 1) AS error
FROM gp_read_error_log('jsontest_malformed_record_with_reject_limit')
ORDER BY error;

SELECT *
FROM jsontest_malformed_record_with_reject_limit_filefrag
ORDER BY id;

SELECT split_part(errmsg, chr(10), 1) AS error
FROM gp_read_error_log('jsontest_malformed_record_with_reject_limit_filefrag')
ORDER BY error;
