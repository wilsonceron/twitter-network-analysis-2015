-- Install in an empty database. Stop and roll back on errors.
\set ON_ERROR_STOP on
BEGIN;
\ir schema.sql
SET LOCAL search_path TO twitter;
\ir distance.sql
\ir functions.sql
COMMIT;
