# Usage

## Offline examples

With GNU Make, Bash, JDK 21 and Python 3.9 or newer, from the repository
root:

```sh
make java-test
python3 analysis/metrics.py examples/network.edges 1
python3 analysis/statistics_report.py
python3 analysis/sentiment.py examples/messages.tsv "bright festival"
python3 -m unittest discover -s tests -p test_research.py
```

## PostgreSQL

Create an empty local database, run the synthetic demo, then install the
empty schema:

```sh
createdb twitter_research
cd twitter-application/database
psql -X -d twitter_research -f demo.sql
psql -X -d twitter_research -f install.sql
```

The demo creates the schema, loads invented rows, checks the functions,
runs reports and rolls back. Neither script drops existing data.

To regenerate the schema from the sanitized model:

```sh
python3 tools/export_schema.py \
  twitter-application/database/model/Modelagem_DB_Twitter.architect
```

## Historical dependencies

Compiling every Java collector requires period libraries documented in the
repository. The C++ Infomap example requires a separately built igraph
C 0.6.4. The offline examples above do not contact external services.
