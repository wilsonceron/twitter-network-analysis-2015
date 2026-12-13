# Code map

| Area | Location | Purpose |
| --- | --- | --- |
| Java collectors | `twitter-application/java/` | 12 modules for streams, searches, profiles and relationships |
| Database schema | `twitter-application/database/schema.sql` | Generated nine-table PostgreSQL DDL |
| Original model | `twitter-application/database/model/` | Sanitized SQL Power Architect model |
| Research queries | `twitter-application/database/queries.sql` | 59 edited SQL queries |
| Database functions | `twitter-application/database/functions.sql` | Hashtag and relationship lookups |
| Sentiment | `analysis/research_classifier.py` | Python 3 naïve Bayes research classifier |
| Statistics | `analysis/statistics_report.py` | Corpus vocabulary and frequency report |
| Network metrics | `analysis/metrics.py` | Breadth-first-search distance and degree |
| Communities | `analysis/communities.cpp` | Infomap example from the later doctoral archive |
| Examples | `examples/` | Small synthetic fixtures |
| Tests | `tests/` | Offline Java and Python tests |
