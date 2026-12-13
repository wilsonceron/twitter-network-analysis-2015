-- Optional additions for the Java collectors, separate from the source model.
\set ON_ERROR_STOP on
BEGIN;
ALTER TABLE twitter.profiles ADD COLUMN dist integer;
ALTER TABLE twitter.tweets ALTER COLUMN tplace_id DROP NOT NULL;
COMMIT;
