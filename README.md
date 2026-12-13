# Twitter Network Analysis (2015)

Historical source code from Wilson Ceron's 2015 master's dissertation at
UNIFESP, *Social Network Analysis — A Study of Twitter* (translated title).
The system collected Twitter data through the REST and Streaming APIs,
stored it in PostgreSQL, and analysed profiles, directed social links,
hashtags, sentiment, geography and communities.

![Historical collection and analysis architecture](docs/assets/architecture.png)

## What is included

- **12 Java collector modules** for streams, searches, profiles,
  friend/follower relationships, batch loading and geographic distance.
- **PostgreSQL database**: a nine-table, 80-column schema generated from the
  original SQL Power Architect model, plus functions, aggregates and
  [59 edited research queries](twitter-application/database/queries.sql).
- **Analysis code**: a Python 3 naïve Bayes sentiment classifier,
  corpus statistics, network metrics and an Infomap community example.
- **Synthetic examples and offline tests** only. No real posts, user
  records or credentials are included.

![PostgreSQL entity-relationship model](docs/assets/er-diagram.png)

The database creation SQL is
[`twitter-application/database/schema.sql`](twitter-application/database/schema.sql).
It is generated from the sanitized original model in
[`twitter-application/database/model/Modelagem_DB_Twitter.architect`](twitter-application/database/model/Modelagem_DB_Twitter.architect)
and checked against the research queries. Connection metadata was removed
from the model copy; the generated SQL is identical to the reviewed schema.

## Historical result

![Communities of users who posted about the 2014 FIFA World Cup](docs/assets/world-cup-communities.jpg)

*Communities detected among users who posted about the 2014 FIFA World Cup,
as reported in the dissertation. Large labels are mostly influencers and
official channels.*

## Run offline

With GNU Make, Bash, JDK 21 and Python 3.9 or newer:

```sh
make java-test
python3 analysis/metrics.py examples/network.edges 1
python3 analysis/statistics_report.py
python3 analysis/sentiment.py examples/messages.tsv "bright festival"
python3 -m unittest discover -s tests -p test_research.py
```

For PostgreSQL, follow the
[database guide](twitter-application/database/README.md) and run the
synthetic demo before installing the empty schema.

## Limitations

This is historical research code from 2014–2015. The Twitter APIs it used
no longer exist in that form, so the collectors are preserved for study,
not live collection. The original data is private and excluded, therefore
the dissertation's numerical results cannot be reproduced from this
repository. `analysis/communities.cpp` comes from the author's later
doctoral archive, not from the master's code, and is included only as a
community-detection example.

Documentation: https://wilsonceron.github.io/twitter-network-analysis-2015/

License: [MIT](LICENSE). See [SECURITY.md](SECURITY.md) for the publication
and privacy checks.
