-- PostgreSQL research notebook | Wilson Francisco Moreira de Souza Seron
-- English edition of queries.sql. Section numbers refer to original source lines.
-- Run demo.sql in an empty database to explore these queries on synthetic data.
-- The insert is commented out and the export returns rows only. All executable statements are reads.
-- For the window functions, go to section 8. For spatial analysis, see sections 3–5.

-- 1. Search runs and directed edges (6–67)
-- Which collection is represented by the latest snapshot?
SELECT date FROM twitter.searchs WHERE search_id = (SELECT min(search_id) FROM twitter.searchs);
SELECT date FROM twitter.searchs WHERE search_id = (SELECT max(search_id) FROM twitter.searchs);
SELECT count(*) FROM twitter.profiles WHERE search_id = (SELECT max(search_id) FROM twitter.searchs);

-- Follow links point from the follower to the account followed.
SELECT user_id, friend_id FROM twitter.friends WHERE user_id = 1;
SELECT follower_id, user_id FROM twitter.followers WHERE user_id = 1;

-- Map both endpoints to profile indices from the same search.
-- The original COPY export wrote to a local path. This statement returns rows only.
SELECT profiles.profile_id AS source, p1.profile_id AS target
FROM twitter.profiles
JOIN twitter.friends USING (user_id, search_id)
JOIN twitter.profiles p1 ON p1.user_id = friends.friend_id AND p1.search_id = friends.search_id
ORDER BY profiles.profile_id, p1.profile_id;

SELECT count(DISTINCT user_id) FROM twitter.friends;
SELECT count(DISTINCT user_id) FROM twitter.followers;

SELECT profiles.profile_id, profiles.valid, profiles.protected, profiles.overflow, profiles.friends
FROM twitter.profiles
JOIN twitter.tweets ON profiles.user_id = tweets.tuser_id AND profiles.search_id = tweets.search_id
WHERE tweets.search_id = 1 AND tweets.t_id = 1;

-- Historical duplicate check. Concurrent writers would also need a unique constraint.
-- INSERT INTO twitter.friends (user_id, search_id, friend_id)
-- SELECT 1, 1, 2
-- WHERE NOT EXISTS (
--     SELECT 1 FROM twitter.friends WHERE user_id = 1 AND search_id = 1 AND friend_id = 2
-- );

SELECT count(*) FROM twitter.friends WHERE search_id = (SELECT max(search_id) FROM twitter.searchs);
SELECT count(*) FROM twitter.followers WHERE search_id = (SELECT max(search_id) FROM twitter.searchs);

-- 2. Frequency distributions (74–81)
-- Count users with each observed volume. Zero-degree nodes are absent from edge tables.
SELECT n1.post_count, count(*) AS users
FROM (
    SELECT count(*) AS post_count FROM twitter.tweets GROUP BY tuser_id
) n1
GROUP BY n1.post_count ORDER BY n1.post_count;

SELECT n1.friend_count, count(*) AS users
FROM (
    SELECT count(*) AS friend_count FROM twitter.friends GROUP BY user_id
) n1
GROUP BY n1.friend_count ORDER BY n1.friend_count;

SELECT n1.follower_count, count(*) AS users
FROM (
    SELECT count(*) AS follower_count FROM twitter.followers GROUP BY user_id
) n1
GROUP BY n1.follower_count ORDER BY n1.follower_count;

-- 3. Check-ins across time and distance (90–167)
-- Remove companions and links before counting repeated check-in prefixes.
SELECT split_part(split_part(tweets.text, 'w/', 1), 'http', 1) AS place, count(*) AS score
FROM twitter.tweets
WHERE tweets.text ~* 'I''m at'
GROUP BY place ORDER BY score DESC LIMIT 100;

SELECT split_part(split_part(tweets.text, 'w/', 1), 'http', 1) AS place, count(*) AS score
FROM twitter.tweets
WHERE created_at BETWEEN timestamp '2014-06-12' AND timestamp '2014-06-13'
  AND tweets.text ~* 'I''m at'
GROUP BY place ORDER BY score DESC LIMIT 100;

-- A weekend night spans two calendar dates. Include the entire 06:00 hour.
SELECT split_part(split_part(tweets.text, 'w/', 1), 'http', 1) AS place, count(*) AS score
FROM twitter.tweets
WHERE created_at >= timestamp '2013-11-01' AND created_at < timestamp '2014-08-01'
  AND ((extract(dow FROM created_at) = 6 AND extract(hour FROM created_at) >= 18)
    OR (extract(dow FROM created_at) = 0 AND extract(hour FROM created_at) <= 6))
  AND tweets.text ~* 'I''m at'
GROUP BY place ORDER BY score DESC LIMIT 1000;

-- Use the synthetic origin (0, 0) in every radius query. Distances are meters.
SELECT split_part(split_part(n2.text, 'w/', 1), 'http', 1) AS place, count(*) AS score
FROM (
    SELECT n1.text FROM (
        SELECT text, twitter.getDistance(latitude, longitude, 0, 0) AS distance_m
        FROM twitter.tweets
        WHERE created_at BETWEEN timestamp '2014-06-12' AND timestamp '2014-06-13'
          AND coordinates IS TRUE
    ) n1 WHERE n1.distance_m < 1000
) n2
WHERE n2.text ~* 'I''m at'
GROUP BY place ORDER BY score DESC LIMIT 100;

SELECT date_trunc('day', created_at) AS day, count(*) AS posts
FROM twitter.tweets
WHERE created_at BETWEEN timestamp '2014-10-14' AND timestamp '2014-10-16 14:00'
GROUP BY day ORDER BY day;

SELECT date_trunc('day', n1.created_at) AS day, count(*) AS score
FROM (
    SELECT created_at, twitter.getDistance(latitude, longitude, 0, 0) AS distance_m
    FROM twitter.tweets
    WHERE created_at BETWEEN timestamp '2014-06-12' AND timestamp '2014-06-13'
      AND coordinates IS TRUE
) n1
WHERE distance_m < 1000
GROUP BY day ORDER BY day;

-- 4. Mention network (172–221)
-- Resolve a target within the same snapshot. Keep missing profiles visible.
SELECT p.profile_id AS source,
       CASE WHEN EXISTS (
           SELECT 1 FROM twitter.profiles target
           WHERE target.user_id = m.user_mention_id AND target.search_id = t.search_id
       ) THEN (
           SELECT target.profile_id::varchar FROM twitter.profiles target
           WHERE target.user_id = m.user_mention_id AND target.search_id = t.search_id
       ) ELSE 'unresolved' END AS target
FROM twitter.profiles p
JOIN twitter.tweets t ON p.user_id = t.tuser_id AND p.search_id = t.search_id
JOIN twitter.mentions m ON t.tweet_id = m.mtweet_id
WHERE t.created_at BETWEEN timestamp '2014-06-12' AND timestamp '2014-06-13'
  AND t.text ~* 'match';

SELECT p.profile_id, t.t_id
FROM twitter.profiles p
JOIN twitter.tweets t ON p.user_id = t.tuser_id AND p.search_id = t.search_id
JOIN twitter.mentions m ON t.tweet_id = m.mtweet_id
WHERE t.text ~* 'match';

-- Compare a narrow five-minute window using an outer join.
SELECT p.profile_id AS source, coalesce(target.profile_id::varchar, 'unresolved') AS target
FROM twitter.profiles p
JOIN twitter.tweets t ON p.user_id = t.tuser_id AND p.search_id = t.search_id
JOIN twitter.mentions m ON t.tweet_id = m.mtweet_id
LEFT JOIN twitter.profiles target ON target.user_id = m.user_mention_id AND target.search_id = t.search_id
WHERE t.created_at BETWEEN timestamp '2014-06-12' AND timestamp '2014-06-12 00:05'
  AND t.text ~* 'match';

-- 5. Geographic filtering and profile selection (228–340)
-- The original haversine function is installed from distance.sql.
SELECT t_id, twitter.getDistance(latitude, longitude, 0, 0) AS distance_m
FROM twitter.tweets WHERE coordinates IS TRUE ORDER BY distance_m;

SELECT n1.t_id, n1.distance_m
FROM (
    SELECT t_id, twitter.getDistance(latitude, longitude, 0, 0) AS distance_m
    FROM twitter.tweets WHERE coordinates IS TRUE
) n1 WHERE n1.distance_m < 1000 ORDER BY distance_m;

SELECT n1.t_id, n1.distance_m
FROM (
    SELECT t_id, twitter.getDistance(latitude, longitude, 0, 0) AS distance_m
    FROM twitter.tweets WHERE coordinates IS TRUE
      AND created_at BETWEEN timestamp '2014-02-16 18:00' AND timestamp '2014-02-16 22:00'
) n1 WHERE n1.distance_m < 1000 ORDER BY distance_m;

SELECT n1.created_at, n1.profile_id, n1.name, n1.distance_m
FROM (
    SELECT t.created_at, p.profile_id, places.name,
           twitter.getDistance(t.latitude, t.longitude, 0, 0) AS distance_m
    FROM twitter.tweets t
    JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
    JOIN twitter.places ON t.tplace_id = places.place_id
    WHERE t.coordinates IS TRUE
      AND t.created_at BETWEEN timestamp '2014-02-16 18:00' AND timestamp '2014-02-16 22:00'
      AND t.text ~* 'match|festival'
) n1 WHERE distance_m < 4000 ORDER BY distance_m;

SELECT t.created_at, t.t_id, h.hashtag
FROM twitter.tweets t
JOIN twitter.tweetshashtags th ON th.thtweet_id = t.tweet_id
JOIN twitter.hashtags h ON h.hashtag_id = th.thhashtag_id
WHERE t.coordinates IS TRUE AND h.hashtag ILIKE 'exam%'
  AND t.created_at BETWEEN timestamp '2014-01-11' AND timestamp '2014-01-12 00:05'
ORDER BY t.created_at LIMIT 10;

SELECT DISTINCT p.profile_id
FROM twitter.tweets t
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
WHERE p.friends IS NULL AND t.text ~* 'match|festival'
  AND p.friends_count <= 5000 AND p.followers_count <= 5000;

-- 6. Network extraction and hashtag cohorts (345–590)
-- functions.sql holds the five original set-returning PL/pgSQL definitions.
-- The text cohort includes other tags from the same authors in the window.
SELECT * FROM twitter.twitter_getfollowers(100, 'match');
SELECT hashtag, count(*) AS score FROM twitter.twitter_gethashtags(0, 'match')
GROUP BY hashtag ORDER BY score DESC;
SELECT hashtag, count(*) AS score
FROM twitter.twitter_gethashtags_date(0, 'match', '2014-06-12', '2014-06-13')
GROUP BY hashtag ORDER BY score DESC;
SELECT hashtag, count(*) AS score
FROM twitter.hashtag_gethashtags_date(0, 'example', '2014-06-12', '2014-06-13')
GROUP BY hashtag ORDER BY score DESC;
SELECT * FROM twitter.twitter_getfriends(100, 'match');

SELECT DISTINCT n1.tuser_id FROM (
    SELECT tuser_id FROM twitter.tweets WHERE text ~* 'match|festival'
) n1;

SELECT n1.created_at, n1.distance_m
FROM (
    SELECT created_at, twitter.getDistance(latitude, longitude, 0, 0) AS distance_m
    FROM twitter.tweets
    WHERE coordinates IS TRUE AND text ~* 'match|festival'
      AND created_at BETWEEN timestamp '2014-01-10' AND timestamp '2014-01-12'
) n1 WHERE distance_m < 3000 ORDER BY distance_m;

SELECT n1.created_at, n1.distance_m, n1.hashtag
FROM (
    SELECT t.created_at, twitter.getDistance(latitude, longitude, 0, 0) AS distance_m, h.hashtag
    FROM twitter.tweets t
    JOIN twitter.tweetshashtags th ON th.thtweet_id = t.tweet_id
    JOIN twitter.hashtags h ON h.hashtag_id = th.thhashtag_id
    WHERE t.coordinates IS TRUE AND t.created_at BETWEEN timestamp '2014-01-01' AND timestamp '2014-01-21'
) n1 WHERE distance_m < 1000 ORDER BY distance_m;

SELECT created_at, t_id FROM twitter.tweets WHERE extract(dow FROM created_at) = 0 ORDER BY created_at;

-- 7. Activity and hourly volume (595–704)
SELECT count(*) FROM twitter.tweets WHERE search_id = (SELECT max(search_id) FROM twitter.searchs);

SELECT p.profile_id, t.created_at FROM twitter.tweets t
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
ORDER BY t.created_at, t.t_id LIMIT 1;

SELECT lang, count(*) AS posts FROM twitter.tweets GROUP BY lang ORDER BY posts DESC;

SELECT p.profile_id, count(*) AS score FROM twitter.followers f
JOIN twitter.profiles p USING (user_id, search_id)
GROUP BY p.profile_id ORDER BY score DESC, p.profile_id LIMIT 10;

SELECT p.profile_id, count(*) AS score FROM twitter.friends f
JOIN twitter.profiles p USING (user_id, search_id)
GROUP BY p.profile_id ORDER BY score DESC, p.profile_id LIMIT 10;

SELECT p.profile_id, count(*) AS score FROM twitter.tweets t
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
GROUP BY p.profile_id ORDER BY score DESC, p.profile_id LIMIT 10;

SELECT tuser_id, count(*) AS score FROM twitter.tweets
GROUP BY tuser_id ORDER BY score DESC, tuser_id LIMIT 10;

-- Latest ingestion can differ from the most recent post by event time.
SELECT p.profile_id, t.created_at, t.coordinates, places.name
FROM twitter.tweets t
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
JOIN twitter.places ON t.tplace_id = places.place_id
WHERE t.t_id = (SELECT max(t_id) FROM twitter.tweets);

SELECT extract(hour FROM created_at) AS hour_of_day, count(*) AS posts
FROM twitter.tweets
WHERE created_at BETWEEN timestamp '2014-01-12' AND timestamp '2014-01-13 00:05'
GROUP BY hour_of_day ORDER BY hour_of_day;

-- IN (1, 5) selects Monday and Friday only. The final query uses the whole workweek.
SELECT extract(hour FROM created_at) AS hour_of_day, count(*) AS posts
FROM twitter.tweets
WHERE created_at BETWEEN timestamp '2014-01-12' AND timestamp '2014-01-13 00:05'
  AND extract(dow FROM created_at) IN (1, 5)
GROUP BY hour_of_day ORDER BY hour_of_day;

SELECT extract(hour FROM created_at) AS hour_of_day, count(*) AS posts
FROM twitter.tweets
WHERE created_at BETWEEN timestamp '2014-01-12' AND timestamp '2014-01-13'
  AND extract(dow FROM created_at) NOT IN (1, 5)
GROUP BY hour_of_day ORDER BY hour_of_day;

SELECT date_trunc('day', created_at) AS day_start FROM twitter.tweets;

SELECT count(*) AS posts FROM twitter.tweets
WHERE created_at BETWEEN timestamp '2014-01-12' AND timestamp '2014-01-12 00:05';

SELECT t_id FROM twitter.tweets
WHERE created_at BETWEEN timestamp '2014-01-12' AND timestamp '2014-01-13 00:05'
  AND extract(dow FROM created_at) BETWEEN 1 AND 5;

-- 8. Hashtag rankings (711–869)
-- A live ten-minute window is normally empty with the historical fixtures.
SELECT h.hashtag, count(*) AS score
FROM twitter.tweetshashtags th
JOIN twitter.hashtags h ON th.thhashtag_id = h.hashtag_id
JOIN twitter.tweets t ON t.tweet_id = th.thtweet_id
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
WHERE t.created_at >= now() - interval '10 minutes'
GROUP BY h.hashtag ORDER BY score DESC, h.hashtag LIMIT 10;

SELECT h.hashtag, count(*) AS score
FROM twitter.tweetshashtags th
JOIN twitter.hashtags h ON th.thhashtag_id = h.hashtag_id
JOIN twitter.tweets t ON t.tweet_id = th.thtweet_id
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
WHERE t.created_at BETWEEN timestamp '2013-12-13' AND timestamp '2013-12-15'
GROUP BY h.hashtag ORDER BY score DESC, h.hashtag;

-- Which individual weekend dates produced the biggest hashtag peaks each month?
-- The inner query counts tag/day pairs. Midnight starts a new calendar day.
-- Partition by both year and month. Resolve equal scores by day and tag.
SELECT n1.month_start, n1.post_day, n1.weekday, n1.hashtag, n1.score, n1.rownum
FROM (
    SELECT date_trunc('month', t.created_at) AS month_start,
           t.created_at::date AS post_day,
           extract(dow FROM t.created_at) AS weekday,
           h.hashtag, count(*) AS score,
           row_number() OVER (
               PARTITION BY date_trunc('month', t.created_at)
               ORDER BY count(*) DESC, t.created_at::date, h.hashtag
           ) AS rownum
    FROM twitter.tweetshashtags th
    JOIN twitter.hashtags h ON th.thhashtag_id = h.hashtag_id
    JOIN twitter.tweets t ON t.tweet_id = th.thtweet_id
    JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
    WHERE t.created_at >= timestamp '2013-11-01' AND t.created_at < timestamp '2014-08-01'
      AND ((extract(dow FROM t.created_at) = 6 AND extract(hour FROM t.created_at) >= 22)
        OR (extract(dow FROM t.created_at) = 0 AND extract(hour FROM t.created_at) <= 6))
    GROUP BY month_start, post_day, weekday, h.hashtag
) n1
WHERE n1.rownum < 11
ORDER BY n1.month_start, n1.rownum;

-- Which tags led each month overall? Each tag can appear only once per month.
SELECT n1.month_start, n1.hashtag, n1.score, n1.rownum
FROM (
    SELECT date_trunc('month', t.created_at) AS month_start,
           h.hashtag, count(*) AS score,
           row_number() OVER (
               PARTITION BY date_trunc('month', t.created_at)
               ORDER BY count(*) DESC, h.hashtag
           ) AS rownum
    FROM twitter.tweetshashtags th
    JOIN twitter.hashtags h ON th.thhashtag_id = h.hashtag_id
    JOIN twitter.tweets t ON t.tweet_id = th.thtweet_id
    JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
    WHERE t.created_at >= timestamp '2013-01-01' AND t.created_at < timestamp '2015-01-01'
    GROUP BY month_start, h.hashtag
) n1
WHERE n1.rownum < 11
ORDER BY n1.month_start, n1.rownum;

SELECT h.hashtag, count(*) AS score
FROM twitter.tweetshashtags th
JOIN twitter.hashtags h ON th.thhashtag_id = h.hashtag_id
JOIN twitter.tweets t ON t.tweet_id = th.thtweet_id
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
WHERE t.created_at >= timestamp '2013-12-01' AND t.created_at < timestamp '2014-01-01'
  AND extract(dow FROM t.created_at) = 6 AND extract(hour FROM t.created_at) >= 18
GROUP BY h.hashtag ORDER BY score DESC, h.hashtag LIMIT 100;

SELECT h.hashtag, count(*) AS score
FROM twitter.tweetshashtags th
JOIN twitter.hashtags h ON th.thhashtag_id = h.hashtag_id
JOIN twitter.tweets t ON t.tweet_id = th.thtweet_id
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
WHERE extract(dow FROM t.created_at) = 6 AND extract(hour FROM t.created_at) = 22
GROUP BY h.hashtag ORDER BY score DESC, h.hashtag LIMIT 10;

SELECT t.created_at, h.hashtag
FROM twitter.tweetshashtags th
JOIN twitter.hashtags h ON th.thhashtag_id = h.hashtag_id
JOIN twitter.tweets t ON t.tweet_id = th.thtweet_id
JOIN twitter.profiles p ON p.user_id = t.tuser_id AND p.search_id = t.search_id
WHERE extract(dow FROM t.created_at) = 0 AND extract(hour FROM t.created_at) < 3
ORDER BY t.created_at, h.hashtag LIMIT 1000;
