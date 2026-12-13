-- Restored research functions. Install in the twitter schema.

CREATE TYPE return_followers as(
 user_id bigint,
 follower_id bigint
);

CREATE OR REPLACE FUNCTION twitter_getfollowers(LimitResult integer , pattern varchar) RETURNS SETOF return_followers AS $$
DECLARE
    userfollower bigint;
BEGIN
    FOR userfollower IN select distinct(profiles.user_id) from  twitter.tweets INNER JOIN twitter.profiles on (profiles.user_id = tweets.tuser_id)
WHERE
profiles.followers is TRUE
AND
tweets.text  ~* pattern
LIMIT LimitResult
     LOOP
        RETURN QUERY SELECT user_id,follower_id from twitter.followers where user_id=userfollower;
    END LOOP;
    RETURN;
END;
$$ LANGUAGE plpgsql;

CREATE TYPE return_hashtags as(
 user_id bigint,
 hashtag varchar
);

CREATE OR REPLACE FUNCTION twitter_gethashtags(LimitResult integer , pattern varchar) RETURNS SETOF return_hashtags AS $$
DECLARE
    userT bigint;
BEGIN
     FOR userT IN select distinct(tweets.tuser_id) from  twitter.tweets
WHERE
tweets.text  ~* pattern
     LOOP
        RETURN QUERY SELECT
                  tweets.tuser_id,
                  hashtags.hashtag
                FROM
                  twitter.hashtags,
                  twitter.tweetshashtags,
                  twitter.tweets
                WHERE
                  tweets.tuser_id = userT
                  AND
                  tweets.hashtag = TRUE
                  AND
                    tweets.tweet_id = tweetshashtags.thtweet_id
                  AND
                    tweetshashtags.thhashtag_id = hashtags.hashtag_id;
    END LOOP;
    RETURN;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION twitter_gethashtags_date(LimitResult integer , pattern varchar, startDate timestamp, endDate timestamp ) RETURNS SETOF return_hashtags AS $$
DECLARE
    userT bigint;
BEGIN
    FOR userT IN select distinct(tweets.tuser_id) from  twitter.tweets
WHERE
tweets.created_at >= startDate and tweets.created_at <= endDate
AND
tweets.text  ~* pattern
     LOOP
        RETURN QUERY SELECT
                  tweets.tuser_id,
                  hashtags.hashtag
                FROM
                  twitter.hashtags,
                  twitter.tweetshashtags,
                  twitter.tweets
                WHERE
                tweets.created_at >= startDate and tweets.created_at <= endDate
                  AND
                  tweets.tuser_id = userT
                  AND
                  tweets.hashtag = TRUE
                  AND
                    tweets.tweet_id = tweetshashtags.thtweet_id
                  AND
                    tweetshashtags.thhashtag_id = hashtags.hashtag_id;
    END LOOP;
    RETURN;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION hashtag_gethashtags_date(LimitResult integer , pattern varchar, startDate timestamp, endDate timestamp ) RETURNS SETOF return_hashtags AS $$
DECLARE
    userT bigint;
BEGIN
    FOR userT IN select distinct(tweets.tuser_id) from twitter.tweets,twitter.hashtags,twitter.tweetshashtags
where
    created_at >=  startDate and created_at <= endDate
and
    tweets.hashtag is TRUE
AND
    tweetshashtags.thtweet_id = tweets.tweet_id
AND
    tweetshashtags.thhashtag_id=hashtags.hashtag_id
AND
    hashtags.hashtag  ~* pattern
     LOOP
        RETURN QUERY SELECT
                  tweets.tuser_id,
                  hashtags.hashtag
                FROM
                  twitter.hashtags,
                  twitter.tweetshashtags,
                  twitter.tweets
                WHERE
                tweets.created_at >= startDate and tweets.created_at <= endDate
                  AND
                  tweets.tuser_id = userT
                  AND
                  tweets.hashtag = TRUE
                  AND
                    tweets.tweet_id = tweetshashtags.thtweet_id
                  AND
                    tweetshashtags.thhashtag_id = hashtags.hashtag_id;
    END LOOP;
    RETURN;
END;
$$ LANGUAGE plpgsql;

CREATE TYPE return_friends as(
 user_id bigint,
 friend_id bigint
);

CREATE OR REPLACE FUNCTION twitter_getFriends(LimitResult integer,  pattern varchar) RETURNS SETOF return_friends AS $$
DECLARE
    userFriend bigint;
BEGIN
    FOR userFriend IN select distinct(profiles.user_id) from  twitter.tweets INNER JOIN twitter.profiles on (profiles.user_id = tweets.tuser_id)
WHERE
profiles.friends is TRUE
AND
tweets.text  ~* pattern
LIMIT LimitResult
     LOOP
        RETURN QUERY SELECT user_id,friend_id from twitter.friends where user_id=userFriend;
    END LOOP;
    RETURN;
END;
$$ LANGUAGE plpgsql;
