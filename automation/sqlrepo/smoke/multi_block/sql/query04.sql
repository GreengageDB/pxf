-- @description query04 for PXF test on Multi Blocked data

WITH scanned AS (
    SELECT pg_catalog.gp_execution_segment() AS segment_id
    FROM pxf_smoke_multi_blocked_data
)
SELECT count(DISTINCT segment_id) > 1 AS check FROM scanned;