# Twitter Network Analysis (2015)

Historical source code from Wilson Ceron's 2015 master's dissertation at
UNIFESP, *Social Network Analysis — A Study of Twitter* (translated title).

The system collected Twitter data through the REST and Streaming APIs,
stored it in PostgreSQL, and analysed profiles, directed social links,
hashtags, sentiment, geography and communities.

![Historical collection and analysis architecture](assets/architecture.png)

- 12 Java collector modules
- PostgreSQL schema with 9 tables and 80 columns
- 59 edited SQL research queries
- Naïve Bayes sentiment analysis in Python
- Network metrics and community-detection example
- Synthetic examples and offline tests only

!!! warning "Historical code"
    This is research code from 2014–2015. The Twitter APIs it used no
    longer exist in that form, and the original private data is excluded,
    so the dissertation's numerical results cannot be reproduced here.
