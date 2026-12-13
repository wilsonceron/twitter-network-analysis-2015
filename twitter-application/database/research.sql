-- Distribution of activity without disclosing individual accounts.
WITH activity AS (
    SELECT search_id, tuser_id, count(*) AS posts
    FROM twitter.tweets GROUP BY search_id, tuser_id
)
SELECT posts, count(*) AS profiles FROM activity GROUP BY posts ORDER BY posts;

SELECT source, count(*) AS posts FROM twitter.tweets
GROUP BY source ORDER BY posts DESC;

-- Geographic grouping used in the election notebook.
SELECT p.country, btrim(split_part(p.full_name, ',', 2)) AS region, count(*) AS posts
FROM twitter.tweets t JOIN twitter.places p ON p.place_id = t.tplace_id
GROUP BY p.country, region ORDER BY posts DESC;

-- Aggregate the original radius query around a synthetic origin.
SELECT count(*) AS nearby_posts FROM twitter.tweets
WHERE coordinates AND twitter.getDistance(latitude, longitude, 0, 0) <= 1000;

-- Hashtag frequency and co-occurrence, counting each unordered pair once.
SELECT h.hashtag, count(*) AS posts
FROM twitter.tweetshashtags th JOIN twitter.hashtags h ON h.hashtag_id = th.thhashtag_id
GROUP BY h.hashtag ORDER BY posts DESC LIMIT 100;

SELECT a.thhashtag_id AS first_tag, b.thhashtag_id AS second_tag, count(*) AS posts
FROM twitter.tweetshashtags a JOIN twitter.tweetshashtags b
  ON a.thtweet_id = b.thtweet_id AND a.thhashtag_id < b.thhashtag_id
GROUP BY a.thhashtag_id, b.thhashtag_id ORDER BY posts DESC;

-- Election-style inclusive and exclusive text filters with invented terms.
SELECT count(*) FILTER (WHERE text ~* 'match' AND text !~* 'break') AS first_only,
       count(*) FILTER (WHERE text ~* 'break' AND text !~* 'match') AS second_only,
       count(*) FILTER (WHERE text !~* 'match|break') AS neither
FROM twitter.tweets;

-- Match windows from both copies of the World Cup notebook (inclusive).
WITH windows(event, starts_at, ends_at) AS (VALUES
    (1, timestamp '2014-06-12 10:00:00', timestamp '2014-06-13 01:00:00'),
    (2, timestamp '2014-06-17 10:00:00', timestamp '2014-06-18 01:00:00'),
    (3, timestamp '2014-06-23 11:00:00', timestamp '2014-06-24 01:00:00'),
    (4, timestamp '2014-06-28 09:00:00', timestamp '2014-06-28 21:00:00'),
    (5, timestamp '2014-07-04 11:00:00', timestamp '2014-07-05 01:00:00'),
    (6, timestamp '2014-07-08 11:00:00', timestamp '2014-07-09 01:00:00'),
    (7, timestamp '2014-07-12 10:00:00', timestamp '2014-07-13 01:00:00'),
    (8, timestamp '2014-07-13 10:00:00', timestamp '2014-07-14 01:00:00')
)
SELECT w.event, count(DISTINCT t.text) AS distinct_messages
FROM windows w LEFT JOIN twitter.tweets t ON t.created_at BETWEEN w.starts_at AND w.ends_at
GROUP BY w.event ORDER BY w.event;

-- Time-of-day distribution and daily or monthly hashtag rankings.
SELECT extract(hour FROM created_at) AS post_hour, count(*) AS posts
FROM twitter.tweets GROUP BY post_hour ORDER BY post_hour;

WITH frequencies AS (
    SELECT unit, date_trunc(unit, t.created_at) AS period, h.hashtag, count(*) AS posts
    FROM twitter.tweets t
    JOIN twitter.tweetshashtags th ON th.thtweet_id = t.tweet_id
    JOIN twitter.hashtags h ON h.hashtag_id = th.thhashtag_id
    CROSS JOIN (VALUES ('day'), ('month')) AS units(unit)
    GROUP BY unit, period, h.hashtag
)
SELECT unit, period, hashtag, posts,
       dense_rank() OVER (PARTITION BY unit, period ORDER BY posts DESC) AS position
FROM frequencies ORDER BY unit, period, posts DESC, hashtag;

SELECT extract(hour FROM t.created_at) AS weekend_hour, h.hashtag, count(*) AS posts
FROM twitter.tweets t
JOIN twitter.tweetshashtags th ON th.thtweet_id = t.tweet_id
JOIN twitter.hashtags h ON h.hashtag_id = th.thhashtag_id
WHERE extract(isodow FROM t.created_at) IN (6, 7)
GROUP BY weekend_hour, h.hashtag ORDER BY weekend_hour, posts DESC;
