# PostgreSQL setup on Debian

The original research ran on Debian with PostgreSQL 9.1. This English guide
keeps the installation, locale, role management and access configuration
steps from the lab notes. The walkthrough targets a fresh local development
machine with PostgreSQL 16 or a compatible newer release.

## 1. Prepare Debian

Use the package sources for your installed Debian release. Check the
configured repositories before making changes. APT can use both sources.list
and files under sources.list.d.

```sh
cat /etc/os-release
apt-cache policy postgresql
sudo apt-get update
sudo apt-get install postgresql postgresql-client locales
pg_lsclusters
psql --version
```

The [PostgreSQL Debian installation guide](https://www.postgresql.org/download/linux/debian/)
covers distribution packages and the PostgreSQL APT repository.

## 2. Check the database cluster and locale

A PostgreSQL cluster is a server instance with a data directory and one
or more databases. Debian packages normally create a main cluster. For an
existing online cluster, inspect the active settings before creating anything.

```sh
sudo -u postgres psql -X -d postgres -c 'SHOW server_version;' \
    -c 'SHOW data_directory;' -c 'SHOW server_encoding;' \
    -c 'SHOW lc_collate;' -c 'SHOW lc_ctype;'
locale -a | grep -i pt_br
```

For the Portuguese locale used in the study, enable pt_BR.UTF-8 through
`sudo dpkg-reconfigure locales` if missing. The example below sets the
locale on the research database using template0. Use the locale spelling
reported by the server host. If Portuguese sorting is unnecessary, omit
the locale option.

The historical manual alternative was
`initdb --locale=pt_BR.UTF-8 --encoding=UTF8 -D /path/to/empty/data`.
This initializes a separate cluster as its operating-system owner. Skip
this step on a package-managed cluster. Never point it at an existing data
directory. See [initdb](https://www.postgresql.org/docs/16/app-initdb.html).

## 3. Create the project role and database

Use the local PostgreSQL administrator for provisioning. From a terminal
run `sudo -u postgres psql -X -d postgres`, then enter the following in psql.
These instructions assume the role and database are new.

```sql
\set ON_ERROR_STOP on
CREATE ROLE twitter_owner LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
SET password_encryption = 'scram-sha-256';
\password twitter_owner
CREATE DATABASE twitter_research OWNER twitter_owner
    TEMPLATE template0 ENCODING 'UTF8' LC_COLLATE 'pt_BR.UTF-8' LC_CTYPE 'pt_BR.UTF-8';
REVOKE CONNECT ON DATABASE twitter_research FROM PUBLIC;
ALTER ROLE twitter_owner IN DATABASE twitter_research SET search_path = twitter;
\q
```

The [psql password prompt](https://www.postgresql.org/docs/16/app-psql.html)
keeps the secret out of the script. Database ownership lets the project
role create the research schema without cluster-wide administration rights.
The schema is created during the next step.

## 4. Verify the queries and install

From the repository root, use the same shell for the following commands.
The client will prompt when authentication requires a password.

```sh
cd twitter-application/database
export PGHOST=127.0.0.1 PGUSER=twitter_owner PGDATABASE=twitter_research
psql -X -c 'SELECT current_database(), current_user;'
psql -X -f demo.sql
```

The demo runs on an empty database, loads synthetic rows, exercises all
six functions, executes [queries.sql](queries.sql) and rolls back.
Check for a final ROLLBACK. To keep the schema and synthetic data, run
the next commands once after a successful demo.

```sh
psql -X -f install.sql
psql -X -1 -v ON_ERROR_STOP=1 -f sample.sql
psql -X -v ON_ERROR_STOP=1 -f queries.sql
```

For the empty schema alone, stop after install.sql. For collector changes,
see the [model and compatibility notes](README.md).

## 5. Optional read-only account

For a local reviewer of the synthetic database, reconnect as administrator
with `sudo -u postgres psql -X -d twitter_research`. Grant access only after
installation. These grants cover the current tables.

```sql
CREATE ROLE twitter_reader LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE;
SET password_encryption = 'scram-sha-256';
\password twitter_reader
GRANT CONNECT ON DATABASE twitter_research TO twitter_reader;
GRANT USAGE ON SCHEMA twitter TO twitter_reader;
GRANT SELECT ON ALL TABLES IN SCHEMA twitter TO twitter_reader;
\q
```

See [GRANT](https://www.postgresql.org/docs/16/sql-grant.html).
Never provide access to a database containing the original corpus.

## 6. Connection settings

Local execution needs only loopback access. Discover the active files
instead of assuming a version-specific directory.

```sh
sudo -u postgres psql -X -d postgres -c 'SHOW hba_file;' \
    -c 'SHOW config_file;' -c 'SHOW listen_addresses;' -c 'SHOW ssl;'
```

If loopback authentication needs a rule, use the following example in
pg_hba.conf. Review existing rules first. PostgreSQL uses the first match.

```text
host  twitter_research  twitter_owner,twitter_reader  127.0.0.1/32  scram-sha-256
```

For a separate trusted client, prefer an SSH tunnel to loopback. If direct
access is required, restrict the firewall to that client, configure verified
TLS, add only the specific private server address to listen_addresses and
use a hostssl rule for the client's exact address. The example below uses
a documentation address and must be adapted to the deployment.

```text
hostssl  twitter_research  twitter_reader  192.0.2.10/32  scram-sha-256
```

Reload authentication changes with `SELECT pg_reload_conf();` as the
administrator. A change to listen_addresses requires a scheduled restart
of the affected cluster. Verify client certificates and server identity
according to the deployment's TLS policy. See the PostgreSQL references for
[authentication rules](https://www.postgresql.org/docs/16/auth-pg-hba-conf.html)
and [listening addresses](https://www.postgresql.org/docs/16/runtime-config-connection.html).

## Historical environment

The dissertation notes used Debian Squeeze repositories, PostgreSQL 9.1,
Apache, PHP 5 and phpPgAdmin. The original paths included
`/etc/apache2/conf.d/phppgadmin` and `/etc/postgresql/9.1/main/`.
The web interface was an optional administration tool. The SQL workflow
above uses psql directly. Keep any administration interface private.
The original repository entries, shared password, unrestricted host rules
and superuser promotion have been omitted.
