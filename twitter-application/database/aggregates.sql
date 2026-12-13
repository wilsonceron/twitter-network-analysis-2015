-- Aggregate queries adapted from the research notebook.
SELECT date_trunc('day', created_at) AS day, count(*) AS post_count
FROM twitter.tweets
GROUP BY day ORDER BY day;

SELECT lang, count(*) AS post_count
FROM twitter.tweets
GROUP BY lang ORDER BY post_count DESC;

SELECT count(*) AS latest_search_posts
FROM twitter.tweets
WHERE search_id = (SELECT max(search_id) FROM twitter.searchs);
