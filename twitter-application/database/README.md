# Twitter research database

This PostgreSQL reconstruction uses the main SQL Power Architect model.
The two older models each contain 77 columns. Their combined relationship
flag and the earlier hashtag manager fields belong to superseded designs.

## Explore the SQL

Start with [queries.sql](queries.sql), the English edition of the original
research notebook. Its eight sections refer back to the original line ranges.
The copy operation now returns rows locally, the insert is commented out and
function definitions live in separate files. The examples replace personal
identifiers, coordinates and query terms with synthetic inputs. Profile joins
include the search ID. The monthly rankings separate years and break ties
deterministically.

The synthetic December 2013 results rank music first with two posts and
lights second with one. In December 2014 lights stands alone. The weekend
report ranks tag and date pairs, so music appears on both Saturday and Sunday.

For Debian installation, Brazilian Portuguese locale, permissions and
connection settings, see [PostgreSQL setup](postgresql-setup.md).

## Install or test

From the repository root with PostgreSQL 16 and psql, choose an empty
database. To create one locally and test before installing, run:

```sh
createdb twitter_research
cd twitter-application/database
psql -X -d twitter_research -f demo.sql
psql -X -d twitter_research -f install.sql
```

The demo creates the schema, loads invented rows for every table, checks
all six functions, runs the reports and rolls back. Run it before installation.
The installer creates a persistent empty schema and functions in one
transaction. Both stop if the schema exists. Neither drops existing data.
For a standalone SQL script in a graphical editor, use the output of
`make database-sql` from the repository root.

If using the Java collector layout, run
`psql -X -d twitter_research -f collector.sql` after installation.
It adds profiles.dist for hop counts and permits missing tweets.tplace_id.
The JDBC session needs the twitter schema on its search path because
the collectors also use unqualified names. The network crawler now writes
friend_id and follower_id in place of the old profile reference pair.
These changes address schema differences only. No live collection is needed.

## Model audit

[Generated DDL](schema.sql) contains 80 columns, nine primary keys, seven
explicit sequences with nextval defaults and OWNED BY links and eight foreign keys. It follows physical names,
including searchs.date (logical name search_date) and PostgreSQL's lowercase
tweetshashtags. The original Power Architect export maps JDBC FLOAT to REAL, timestamps have no time
zone and zero-length VARCHAR metadata maps to unrestricted varchar.

| Table | Primary key | Reference |
| --- | --- | --- |
| searchs | search_id | Search run |
| profiles | user_id, search_id | searchs |
| friends | fr_id, user_id, search_id | profiles |
| followers | fo_id, user_id, search_id | profiles |
| places | place_id | Geographic metadata |
| tweets | tweet_id | profiles, places |
| mentions | mention_id | tweets |
| hashtags | hashtag_id | Tag dictionary |
| tweetshashtags | thtweet_id, thhashtag_id | tweets, hashtags |

A sanitized copy of the original model is included in
[`model/Modelagem_DB_Twitter.architect`](model/Modelagem_DB_Twitter.architect).
Historical connection metadata was removed; tables, columns and
relationships are unchanged. Re-export and compare with:

```sh
mkdir -p build
python3 tools/export_schema.py \
  twitter-application/database/model/Modelagem_DB_Twitter.architect \
  > build/schema.sql
diff -u twitter-application/database/schema.sql build/schema.sql
```

## Source coverage

* [Distance](distance.sql) preserves the original haversine calculation in meters.
* [Functions](functions.sql) restores three composite types, two link lookups
  and three hashtag queries. The original hashtag routines accept a limit
  argument but do not apply it. The link functions group by user across
  searches. Run on one search for a single snapshot.
* [Aggregates](aggregates.sql) and [research reports](research.sql) adapt
  the general, election and World Cup notebooks. Both match scripts have
  the same eight time windows. Text filters use synthetic terms. These are
  selected reports, excluding duplicate fragments, account lookups, raw post
  exports, connection settings and administrative commands.

The offline tests use SQLite to check relationships, constraints and Java
write targets. PostgreSQL sequences and PL/pgSQL require the psql demo.
