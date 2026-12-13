-- Synthetic records for a fresh schema with sequences starting at 1.
INSERT INTO twitter.searchs (date) VALUES ('2014-06-12 10:00:00');
INSERT INTO twitter.profiles (user_id, search_id, valid, followers, friends)
VALUES (1, 1, true, true, true), (2, 1, true, false, false);
INSERT INTO twitter.friends (user_id, search_id, friend_id) VALUES (1, 1, 2);
INSERT INTO twitter.followers (user_id, search_id, follower_id) VALUES (1, 1, 2);
INSERT INTO twitter.places (place_id, place_type, name, full_name, country,
                            country_code, url, coordinates)
VALUES ('grid', 'city', 'Demo', 'Demo, Grid', 'Example', 'XX', 'https://example.invalid', '0,0');
INSERT INTO twitter.tweets (tweet_id, search_id, tuser_id, created_at, text,
    source, truncated, coordinates, latitude, longitude, mention, hashtag,
    favorited, retweeted, rt, tplace_id, lang)
VALUES (10, 1, 1, '2014-06-12 12:00:00', 'Synthetic match', 'demo', false,
        true, 0, 0, true, true, false, false, false, 'grid', 'en'),
       (11, 1, 2, '2014-06-13 12:00:00', 'Synthetic break', 'demo', false,
        false, NULL, NULL, false, false, false, false, false, 'grid', 'en');
INSERT INTO twitter.mentions (mtweet_id, user_mention_id) VALUES (10, 2);
INSERT INTO twitter.hashtags (hashtag) VALUES ('example');
INSERT INTO twitter.tweetshashtags (thtweet_id, thhashtag_id) VALUES (10, 1);

-- Saturday evening, Sunday morning and the same month in two years.
INSERT INTO twitter.tweets (tweet_id, search_id, tuser_id, created_at, text,
    source, truncated, coordinates, latitude, longitude, mention, hashtag,
    favorited, retweeted, rt, tplace_id, lang)
VALUES
    (12, 1, 2, '2013-12-14 22:15', 'I''m at Demo Hall w/ friends', 'demo',
     false, true, 0, 0, false, true, false, false, false, 'grid', 'en'),
    (13, 1, 2, '2013-12-15 01:15', 'Synthetic festival', 'demo',
     false, true, 0, 0, false, true, false, false, false, 'grid', 'en'),
    (14, 1, 2, '2014-12-14 01:15', 'Synthetic encore', 'demo',
     false, true, 0, 0, false, true, false, false, false, 'grid', 'en');
INSERT INTO twitter.hashtags (hashtag) VALUES ('music'), ('lights');
INSERT INTO twitter.tweetshashtags (thtweet_id, thhashtag_id)
VALUES (12, 2), (12, 3), (13, 2), (14, 3);
