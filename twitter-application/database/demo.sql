-- Test all nine tables without retaining objects or rows.
\set ON_ERROR_STOP on
BEGIN;
\ir schema.sql
SET LOCAL search_path TO twitter;
\ir distance.sql
\ir functions.sql
\ir sample.sql
DO $check$
DECLARE
    first_day timestamp := '2014-06-12';
    last_day timestamp := '2014-06-13';
BEGIN
    IF abs(getDistance(0, 0, 0, 1) - 111195) > 2
       OR (SELECT count(*) FROM twitter_getfollowers(10, 'match')) <> 1
       OR (SELECT count(*) FROM twitter_getfriends(10, 'match')) <> 1
       OR (SELECT count(*) FROM twitter_gethashtags(0, 'match')) <> 1
       OR (SELECT count(*) FROM twitter_gethashtags_date(0, 'match', first_day, last_day)) <> 1
       OR (SELECT count(*) FROM hashtag_gethashtags_date(0, 'example', first_day, last_day)) <> 1
    THEN
        RAISE EXCEPTION 'Unexpected research function result';
    END IF;
END;
$check$;
\ir aggregates.sql
\ir research.sql
\ir queries.sql
ROLLBACK;
