SELECT *
FROM jsontest_mismatched_types_with_reject_limit
ORDER BY type_int;

SELECT errmsg AS error
FROM gp_read_error_log('jsontest_mismatched_types_with_reject_limit')
ORDER BY error;
