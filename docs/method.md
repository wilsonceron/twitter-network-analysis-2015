# Method

## Collection

Twelve independent Java modules covered stream ingestion, search creation,
profile retrieval, friend and follower relationships, batch loading and
geographic distance. They used the historical Twitter REST and Streaming
APIs and are preserved for code study.

## Storage

Collected records were stored in PostgreSQL. The schema has nine tables —
`searchs`, `profiles`, `friends`, `followers`, `places`, `tweets`,
`mentions`, `hashtags` and `tweetshashtags` — with 80 columns and eight
foreign keys.

![PostgreSQL entity-relationship model](assets/er-diagram.png)

The creation SQL is generated from the original SQL Power Architect model.
The model copy in the repository is sanitized: historical connection
metadata was removed, while tables, columns and relationships are unchanged.

## Analysis

- SQL research queries for hashtags, mentions, check-ins, rankings and
  geographic distance, including a haversine function.
- Naïve Bayes sentiment classification with Portuguese preprocessing.
- Directed-network metrics and community detection.
- Geographic analysis from coordinates and place metadata.
