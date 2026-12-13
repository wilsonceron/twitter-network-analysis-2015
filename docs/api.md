# Code reference

Classes, methods and functions of the historical code, generated from the
source signatures. The map below shows where each area lives; the sections
after it document the Python functions and the Java classes module by module.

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


## Python


### `analysis/metrics.py`

Measure a simple directed network and distances from a seed vertex.


#### `measure(lines, seed)`

Reads directed `source;target` edges and returns, per vertex, in-degree, out-degree and breadth-first distance from the seed vertex (`None` when unreachable).


### `analysis/research_classifier.py`

Python 3 port of the shared World Cup and election classification workflow.


#### `normalize(message)`

Lowercases a message and strips URLs, mentions and punctuation for classification.


#### `get_words(messages)`

Flattens the token lists of labeled messages into one word list for frequency counting.


#### `extract_features(document, vocabulary)`

Returns binary word-presence features of a document over the vocabulary.


#### `train(rows)`

Trains the naïve Bayes classifier on labeled rows and returns a `classify` function.


##### `classify(message)` (nested)

Classifies one message with the trained model (returned by `train`).


#### `daily_counts(rows, classify)`

Counts classified messages per day and label.


### `analysis/sentiment.py`

Offline Bernoulli naive Bayes with binary word-presence features.


#### `tokens(message)`

Tokenizes a message into lowercase alphabetic words.


#### `train(lines)`

Trains a Bernoulli naïve Bayes model on `label<TAB>message` lines; returns the `predict` function and the lexical diversity of the corpus.


##### `predict(message)` (nested)

Predicts the label of one message (returned by `train`).


##### `score(label)` (nested)

Log-probability score of a label for the message being predicted.


### `analysis/statistics_report.py`

Corpus statistics from the historical frequency analysis scripts.


### `tools/export_schema.py`

Export the reviewed SQL Power Architect model without connection metadata.


#### `identifier(name)`

Validates a SQL identifier against a strict pattern and returns it lowercased.


#### `export(path)`

Reads the SQL Power Architect model and returns the generated PostgreSQL DDL for the nine-table schema, without connection metadata.


## Java collectors

Twelve historical modules under `twitter-application/java/`, each a small
standalone collector. Public classes and their public methods are listed per
module; signatures are as written in the 2014–2015 source.


### Module `distance`


#### `App` — `twitter-application/java/distance/src/App.java`

- `void main(String[] args)`
- `float distanceInMeters(float lat1,float lon1, float lat2, float lon2)`
- `float deg2rad(float deg)`


### Module `file-stream`


#### `TwitterConsumer` — `twitter-application/java/file-stream/src/TwitterConsumer.java`

- constructor `TwitterConsumer(String accessToken, String accessSecret, String consumerKey, String consumerSecret, String url, String prefix)`
- `void main(String[] args)`
- `void run()`


### Module `follower-list`


#### `App` — `twitter-application/java/follower-list/src/App.java`

- `void main(String[] args)`


#### `ConnectionManager` — `twitter-application/java/follower-list/src/ConnectionManager.java`

- `ConnectionManager getInstance()`
- `int getResponseCode()`
- `JSONObject getUrlConnection(String url)`


#### `DataBase` — `twitter-application/java/follower-list/src/DataBase.java`

- `int copyIntoFollowers(String csvFilePath)`
- `boolean areFollowersOnDatabase(int search_id, String user_id,
            String follower_id)`
- `int addFollowerRelationship(int search_id, Long user1, Long user2)`
- `boolean isFollowers(long user_id, int search_id)`
- `int setFollowers(int search_id, long user_id, boolean enable)`
- `int getSearchID()`
- `int getFirstProfile_id(int search_id)`
- `int getNextProfile_id(int profile_id, int search_id)`
- `int getLastProfile_id(int search_id)`
- `User getUserOnDatabase(long user_id, int search_id)`


#### `DbThread` — `twitter-application/java/follower-list/src/DbThread.java`

- `void setParams(int search_id, String user_id, int i, int size, ArrayList<Long> userFollowers)`
- `void run()`
- `void addCsv(String csvFile)`


#### `Json` — `twitter-application/java/follower-list/src/Json.java`

- constructor `Json(String url)`
- `Boolean getSuccess()`
- `int getResponseCode()`
- `JSONObject readJsonFromUrl()`


#### `ThreadManager` — `twitter-application/java/follower-list/src/ThreadManager.java`

- constructor `ThreadManager()`
- `void setListSize(int listSize)`
- `void setSearch_id(int search_id)`
- `void addUser(ArrayList<Long> userFollowers)`


#### `User` — `twitter-application/java/follower-list/src/User.java`

- constructor `User(String user_id)`
- `int getResponseCode()`
- `ArrayList<Long> getFollowers()`
- `void ShowFollowers()`
- `void sleepOneTime(int time)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `boolean isValid()`
- `void setValid(boolean valid)`
- `boolean isRestrict()`
- `void setRestrict(boolean restrict)`
- `boolean isOverflow()`
- `void setOverflow(boolean overflow)`


### Module `follower-profiles`


#### `App` — `twitter-application/java/follower-profiles/src/App.java`

- `void main(String[] args)`


#### `ConnectionManager` — `twitter-application/java/follower-profiles/src/ConnectionManager.java`

- `ConnectionManager getInstance()`
- `int getResponseCode()`
- `JSONObject getUrlConnection(String url)`
- `void sleepOneTime()`


#### `DataBase` — `twitter-application/java/follower-profiles/src/DataBase.java`

- `boolean isUserOnDatabase(int search_id, String user_id)`
- `int getSearchID()`
- `Long getFollower(int fo_id, int search_id)`
- `int getFirstFollowerId(int search_id)`
- `int getNextFollower_id(int fo_id, int search_id)`
- `int getLastFollowerId(int search_id)`
- `int saveProfile(int search_id,User user)`
- `String twitterFormatToTimeStamp(String dateText)`
- `Date twitterDateToJavaDate(String dateText)`


#### `Json` — `twitter-application/java/follower-profiles/src/Json.java`

- constructor `Json(String url)`
- `Boolean getSuccess()`
- `int getResponseCode()`
- `JSONObject readJsonFromUrl()`


#### `User` — `twitter-application/java/follower-profiles/src/User.java`

- constructor `User(String user_id)`
- `int getResponseCode()`
- `void sleepOneTime(int time)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `boolean isValid()`
- `void setValid(boolean valid)`
- `String getName()`
- `void setName(String name)`
- `String getScreen_name()`
- `void setScreen_name(String screen_name)`
- `String getLocation()`
- `void setLocation(String location)`
- `String getUrl()`
- `void setUrl(String url)`
- `String getDescription()`
- `void setDescription(String description)`
- `boolean isRestrict()`
- `void setRestrict(boolean restrict)`
- `long getFollowers_count()`
- `void setFollowers_count(long followers_count)`
- `long getFriends_count()`
- `void setFriends_count(long friends_count)`
- `long getListed_count()`
- `void setListed_count(long listed_count)`
- `String getCreated_at()`
- `void setCreated_at(String created_at)`
- `long getFavourites_count()`
- `void setFavourites_count(long favourites_count)`
- `long getUtc_offset()`
- `void setUtc_offset(long utc_offset)`
- `String getTime_zone()`
- `void setTime_zone(String time_zone)`
- `boolean isGeo_enabled()`
- `void setGeo_enabled(boolean geo_enabled)`
- `boolean isVerified()`
- `void setVerified(boolean verified)`
- `long getStatuses_count()`
- `void setStatuses_count(long statuses_count)`
- `String getLang()`
- `void setLang(String lang)`
- `boolean isContributors_enabled()`
- `void setContributors_enabled(boolean contributors_enabled)`
- `boolean isIs_translator()`
- `void setIs_translator(boolean is_translator)`
- `String getProfile_image_url()`
- `void setProfile_image_url(String profile_image_url)`
- `String getStatus_created_at()`
- `void setStatus_created_at(String status_created_at)`
- `String getStatus_text()`
- `void setStatus_text(String status_text)`
- `long getStatus_retweet_count()`
- `void setStatus_retweet_count(long status_retweet_count)`
- `float getRatio()`
- `void setRatio(float ratio)`
- `boolean isOverflow()`
- `void setOverflow(boolean overflow)`
- `String toString()`
- `String showProfile()`
- `void makeProfile()`


### Module `follower-relationships`


#### `App` — `twitter-application/java/follower-relationships/src/App.java`

- `void main(String[] args)`


#### `ConnectionManager` — `twitter-application/java/follower-relationships/src/ConnectionManager.java`

- `ConnectionManager getInstance()`
- `int getResponseCode()`
- `JSONObject getUrlConnection(String url)`


#### `DataBase` — `twitter-application/java/follower-relationships/src/DataBase.java`

- `int copyIntoFollowers(String csvFilePath)`
- `int addFollowerRelationship(int search_id, Long user1, Long user2)`
- `int setFollowers(int search_id, long user_id,boolean enable)`
- `int getSearchID()`
- `int getFirstUser_id(int search_id)`
- `int getNextUser_id(int t_id, int search_id)`
- `int getLastUser_id(int search_id)`
- `User getUserOnDatabase(long t_id, int search_id)`


#### `DbThread` — `twitter-application/java/follower-relationships/src/DbThread.java`

- `void setParams(int search_id, String user_id, int i, int size, ArrayList<Long> userFollowers)`
- `void run()`
- `void addCsv(String csvFile)`


#### `Json` — `twitter-application/java/follower-relationships/src/Json.java`

- constructor `Json(String url)`
- `Boolean getSuccess()`
- `int getResponseCode()`
- `JSONObject readJsonFromUrl()`


#### `ThreadManager` — `twitter-application/java/follower-relationships/src/ThreadManager.java`

- constructor `ThreadManager()`
- `void setListSize(int listSize)`
- `void setSearch_id(int search_id)`
- `void addUser(ArrayList<Long> userFollowers)`


#### `User` — `twitter-application/java/follower-relationships/src/User.java`

- constructor `User(String user_id)`
- `int getResponseCode()`
- `ArrayList<Long> getFollowers()`
- `void showFollowers()`
- `void sleepOneTime(int time)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `boolean isValid()`
- `void setValid(boolean valid)`
- `boolean isRestrict()`
- `void setRestrict(boolean restrict)`
- `boolean isOverflow()`
- `void setOverflow(boolean overflow)`
- `void setFollowers(boolean followers)`
- `boolean isFollowers()`


### Module `friend-list`


#### `App` — `twitter-application/java/friend-list/src/App.java`

- `void main(String[] args)`


#### `ConnectionManager` — `twitter-application/java/friend-list/src/ConnectionManager.java`

- `ConnectionManager getInstance()`
- `int getResponseCode()`
- `JSONObject getUrlConnection(String url)`


#### `DataBase` — `twitter-application/java/friend-list/src/DataBase.java`

- `int copyIntoFriends(String csvFilePath)`
- `boolean areFriendsOnDatabase(int search_id, String user_id,
            String friend_id)`
- `int addFriendRelationship(int search_id, Long user1, Long user2)`
- `boolean isFriends(long user_id, int search_id)`
- `int setFriends(int search_id, long user_id, boolean enable)`
- `int getSearchID()`
- `int getFirstProfile_id(int search_id)`
- `int getNextProfile_id(int profile_id, int search_id)`
- `int getLastProfile_id(int search_id)`
- `User getUserOnDatabase(long user_id, int search_id)`


#### `DbThread` — `twitter-application/java/friend-list/src/DbThread.java`

- `void setParams(int search_id, String user_id, int i, int size, ArrayList<Long> userFriends)`
- `void run()`
- `void addCsv(String csvFile)`


#### `Json` — `twitter-application/java/friend-list/src/Json.java`

- constructor `Json(String url)`
- `Boolean getSuccess()`
- `int getResponseCode()`
- `JSONObject readJsonFromUrl()`


#### `ThreadManager` — `twitter-application/java/friend-list/src/ThreadManager.java`

- constructor `ThreadManager()`
- `void setListSize(int listSize)`
- `void setSearch_id(int search_id)`
- `void addUser(ArrayList<Long> userFriends)`


#### `User` — `twitter-application/java/friend-list/src/User.java`

- constructor `User(String user_id)`
- `int getResponseCode()`
- `ArrayList<Long> getFriends()`
- `void ShowFriends()`
- `void sleepOneTime(int time)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `boolean isValid()`
- `void setValid(boolean valid)`
- `boolean isRestrict()`
- `void setRestrict(boolean restrict)`
- `boolean isOverflow()`
- `void setOverflow(boolean overflow)`


### Module `friend-profiles`


#### `App` — `twitter-application/java/friend-profiles/src/App.java`

- `void main(String[] args)`


#### `ConnectionManager` — `twitter-application/java/friend-profiles/src/ConnectionManager.java`

- `ConnectionManager getInstance()`
- `int getResponseCode()`
- `JSONObject getUrlConnection(String url)`
- `void sleepOneTime()`


#### `DataBase` — `twitter-application/java/friend-profiles/src/DataBase.java`

- `boolean isUserOnDatabase(int search_id, String user_id)`
- `int getSearchID()`
- `int getFirstFriendId(int search_id)`
- `int getNextFriend_id(int fr_id, int search_id)`
- `int getLastFriend_id(int search_id)`
- `Long getFriend(int fr_id, int search_id)`
- `int saveProfile(int search_id,User user)`
- `String twitterFormatToTimeStamp(String dateText)`
- `Date twitterDateToJavaDate(String dateText)`


#### `Json` — `twitter-application/java/friend-profiles/src/Json.java`

- constructor `Json(String url)`
- `Boolean getSuccess()`
- `int getResponseCode()`
- `JSONObject readJsonFromUrl()`


#### `User` — `twitter-application/java/friend-profiles/src/User.java`

- constructor `User(String user_id)`
- `int getResponseCode()`
- `void sleepOneTime(int time)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `boolean isValid()`
- `void setValid(boolean valid)`
- `String getName()`
- `void setName(String name)`
- `String getScreen_name()`
- `void setScreen_name(String screen_name)`
- `String getLocation()`
- `void setLocation(String location)`
- `String getUrl()`
- `void setUrl(String url)`
- `String getDescription()`
- `void setDescription(String description)`
- `boolean isRestrict()`
- `void setRestrict(boolean restrict)`
- `long getFollowers_count()`
- `void setFollowers_count(long followers_count)`
- `long getFriends_count()`
- `void setFriends_count(long friends_count)`
- `long getListed_count()`
- `void setListed_count(long listed_count)`
- `String getCreated_at()`
- `void setCreated_at(String created_at)`
- `long getFavourites_count()`
- `void setFavourites_count(long favourites_count)`
- `long getUtc_offset()`
- `void setUtc_offset(long utc_offset)`
- `String getTime_zone()`
- `void setTime_zone(String time_zone)`
- `boolean isGeo_enabled()`
- `void setGeo_enabled(boolean geo_enabled)`
- `boolean isVerified()`
- `void setVerified(boolean verified)`
- `long getStatuses_count()`
- `void setStatuses_count(long statuses_count)`
- `String getLang()`
- `void setLang(String lang)`
- `boolean isContributors_enabled()`
- `void setContributors_enabled(boolean contributors_enabled)`
- `boolean isIs_translator()`
- `void setIs_translator(boolean is_translator)`
- `String getProfile_image_url()`
- `void setProfile_image_url(String profile_image_url)`
- `String getStatus_created_at()`
- `void setStatus_created_at(String status_created_at)`
- `String getStatus_text()`
- `void setStatus_text(String status_text)`
- `long getStatus_retweet_count()`
- `void setStatus_retweet_count(long status_retweet_count)`
- `float getRatio()`
- `void setRatio(float ratio)`
- `boolean isOverflow()`
- `void setOverflow(boolean overflow)`
- `String toString()`
- `String showProfile()`
- `void makeProfile()`


### Module `friend-relationships`


#### `App` — `twitter-application/java/friend-relationships/src/App.java`

- `void main(String[] args)`


#### `ConnectionManager` — `twitter-application/java/friend-relationships/src/ConnectionManager.java`

- `ConnectionManager getInstance()`
- `int getResponseCode()`
- `JSONObject getUrlConnection(String url)`


#### `DataBase` — `twitter-application/java/friend-relationships/src/DataBase.java`

- `int copyIntoFriends(String csvFilePath)`
- `int addFriendRelationship(int search_id, Long user1, Long user2)`
- `int setFriends(int search_id, long user_id,boolean enable)`
- `int getSearchID()`
- `int getFirstUser_id(int search_id)`
- `int getNextUser_id(int t_id, int search_id)`
- `int getLastUser_id(int search_id)`
- `long getUser(long t_id, int search_id)`
- `User getUserOnDatabase(long t_id, int search_id)`


#### `DbThread` — `twitter-application/java/friend-relationships/src/DbThread.java`

- `void setParams(int search_id, String user_id, int i, int size, ArrayList<Long> userFriends)`
- `void run()`
- `void addCsv(String csvFile)`


#### `Json` — `twitter-application/java/friend-relationships/src/Json.java`

- constructor `Json(String url)`
- `Boolean getSuccess()`
- `int getResponseCode()`
- `JSONObject readJsonFromUrl()`


#### `ThreadManager` — `twitter-application/java/friend-relationships/src/ThreadManager.java`

- constructor `ThreadManager()`
- `void setListSize(int listSize)`
- `void setSearch_id(int search_id)`
- `void addUser(ArrayList<Long> userFriends)`


#### `User` — `twitter-application/java/friend-relationships/src/User.java`

- constructor `User(String user_id)`
- `int getResponseCode()`
- `ArrayList<Long> getFriends()`
- `void ShowFriends()`
- `void sleepOneTime(int time)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `boolean isValid()`
- `void setValid(boolean valid)`
- `boolean isRestrict()`
- `void setRestrict(boolean restrict)`
- `boolean isOverflow()`
- `void setOverflow(boolean overflow)`
- `void setFriends(boolean friends)`
- `boolean isFriends()`


### Module `network-crawler`


#### `App` — `twitter-application/java/network-crawler/src/App.java`

- `void main(String[] args)`


#### `ConnectionManager` — `twitter-application/java/network-crawler/src/ConnectionManager.java`

- `ConnectionManager getInstance()`
- `int getResponseCode()`
- `JSONObject getUrlConnection(String url)`
- `void sleepOneTime(int time)`


#### `DataBase` — `twitter-application/java/network-crawler/src/DataBase.java`

- `User getUser(String id)`
- `boolean isOnDatabase(int search_id, Long user_id)`
- `int addFriendRelationship(int search_id, Long user1, Long user2)`
- `int addFollowerRelationship(int search_id, Long user1, Long user2)`
- `int generateNewSearch()`
- `int saveProfile(int search_id)`
- `String twitterFormatToTimeStamp(String dateText)`
- `void updateDistance(int search_id, Long id, Long follower_id)`
- `Date twitterDateToJavaDate(String dateText)`


#### `Json` — `twitter-application/java/network-crawler/src/Json.java`

- constructor `Json(String url)`
- `Boolean getSuccess()`
- `int getResponseCode()`
- `JSONObject readJsonFromUrl()`


#### `User` — `twitter-application/java/network-crawler/src/User.java`

- constructor `User(String user_id)`
- `ArrayList<Long> getFollowers()`
- `ArrayList<Long> getFriends()`
- `ArrayList getProfile()`
- `int getResponseCode()`
- `String getUser_id()`
- `Boolean isRestrict()`
- `Boolean isValid()`
- `void ShowFollowers()`
- `void ShowFriends()`
- `void showProfile()`
- `void sleepOneTime(int time)`
- `String toString()`


#### `MyProxy` — `twitter-application/java/network-crawler/src/proxy/MyProxy.java`

- constructor `MyProxy(String host, int port)`
- constructor `MyProxy(String host, int port, String user, String password)`
- `String getHost()`
- `int getPort()`
- `String getUser()`
- `String getPassword()`
- `boolean isAuth()`
- `String toString()`


#### `ProxyManager` — `twitter-application/java/network-crawler/src/proxy/ProxyManager.java`

- `ProxyManager getInstance(String ProxiesListPath)`
- `int getIndex()`
- `int getProxyListSize()`
- `MyProxy getProxy()`
- `void createAndUpdateProxyList(boolean update)`


### Module `new-search`


#### `App` — `twitter-application/java/new-search/src/App.java`

- `void main(String[] args)`


#### `DataBase` — `twitter-application/java/new-search/src/DataBase.java`

- `int getLastSearchID()`
- `Timestamp getLastSearchDate()`
- `int generateNewSearch()`


### Module `news-search`


#### `App` — `twitter-application/java/news-search/src/App.java`

- `void main(String[] args)`


#### `DataBase` — `twitter-application/java/news-search/src/DataBase.java`

- `int getLastSearchID()`
- `Timestamp getLastSearchDate()`
- `int generateNewSearch()`


### Module `stream`


#### `App` — `twitter-application/java/stream/src/App.java`

- `void main(String[] args)`


#### `DataBase` — `twitter-application/java/stream/src/DataBase.java`

- `String getParams()`
- `String getAccessToken()`
- `String getAccessSecret()`
- `String getConsumerKey()`
- `String getConsumerSecret()`
- `boolean saveMentions(String mtweet_id, String user_mention_id)`
- `boolean saveUser(int search_id, User user)`
- `boolean saveTweet(int search_id, Tweet tweet)`
- `boolean saveTweetHashTag(String tweet_id, int hashtag_id)`
- `boolean savePlace(Place place)`
- `boolean isTweetOnDataBase(int search_id, String tweet_id)`
- `int saveMentionsOnDataBase(String tweet_id, String user_mention)`
- `boolean isMentionOnDatabase(String mtweet_id,String user_mention_id)`
- `int getLastSearchID()`
- `int getHashTagId(String hashtag)`
- `Date twitterDateToJavaDate(String dateText)`


#### `Location` — `twitter-application/java/stream/src/Location.java`

- constructor `Location(String id)`
- `String getId()`
- `void setId(String id)`
- `String getCoordinates()`
- `void setCoordinates(String coordinates)`
- `String getPlace_type()`
- `void setPlace_type(String place_type)`
- `String getName()`
- `void setName(String name)`
- `String getCountry_code()`
- `void setCountry_code(String country_code)`
- `String getUrl()`
- `void setUrl(String url)`
- `String getCountry()`
- `void setCountry(String country)`
- `String getFull_name()`
- `void setFull_name(String full_name)`
- `String showLocation()`


#### `Place` — `twitter-application/java/stream/src/Place.java`

- constructor `Place(String id)`
- `String getId()`
- `void setId(String id)`
- `String getCoordinates()`
- `void setCoordinates(String coordinates)`
- `String getPlace_type()`
- `void setPlace_type(String place_type)`
- `String getName()`
- `void setName(String name)`
- `String getCountry_code()`
- `void setCountry_code(String country_code)`
- `String getUrl()`
- `void setUrl(String url)`
- `String getCoordinates_type()`
- `void setCoordinates_type(String coordinates_type)`
- `String getCountry()`
- `void setCountry(String country)`
- `String getFull_name()`
- `void setFull_name(String full_name)`
- `String showLocation()`


#### `Stream` — `twitter-application/java/stream/src/Stream.java`

- constructor `Stream()`
- `void run()`


#### `Tweet` — `twitter-application/java/stream/src/Tweet.java`

- constructor `Tweet(String tweet_id)`
- `float getLatitude()`
- `void setLatitude(float latitude)`
- `float getLongitude()`
- `void setLongitude(float longitude)`
- `String getRT_tweet_id()`
- `boolean isCoordinates()`
- `void setCoordinates(boolean coordinates)`
- `void setRT_tweet_id(String rT_tweet_id)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `String getRt_tweet_id()`
- `void setRt_tweet_id(String rt_tweet_id)`
- `boolean isMention()`
- `void setMention(boolean mention)`
- `String getUser_mentions()`
- `void setUser_mentions(String user_mentions)`
- `boolean isHashtag()`
- `void setHashtag(boolean hashtag)`
- `String getTweet_id()`
- `void setTweet_id(String tweet_id)`
- `String getCreated_at()`
- `void setCreated_at(String created_at)`
- `String getText()`
- `void setText(String text)`
- `String getSource()`
- `void setSource(String source)`
- `boolean isTruncated()`
- `void setTruncated(boolean truncated)`
- `String getIn_reply_to_status_id()`
- `void setIn_reply_to_status_id(String in_reply_to_status_id)`
- `String getIn_reply_to_user_id()`
- `void setIn_reply_to_user_id(String in_reply_to_user_id)`
- `String getIn_reply_to_screen_name()`
- `void setIn_reply_to_screen_name(String reply_to_screen_name)`
- `String getHashtags()`
- `void setHashtags(String hashtags)`
- `boolean isFavorited()`
- `void setFavorited(boolean favorited)`
- `boolean isRetweeted()`
- `void setRetweeted(boolean retweeted)`
- `boolean isRt()`
- `void setRt(boolean rT)`
- `String getPlace_id()`
- `void setPlace_id(String place_id)`
- `String getLang()`
- `void setLang(String lang)`
- `String toString()`
- `String showTweet()`


#### `User` — `twitter-application/java/stream/src/User.java`

- constructor `User(String user_id)`
- `String getUser_id()`
- `void setUser_id(String user_id)`
- `boolean isValid()`
- `void setValid(boolean valid)`
- `String getName()`
- `void setName(String name)`
- `String getScreen_name()`
- `void setScreen_name(String screen_name)`
- `String getLocation()`
- `void setLocation(String location)`
- `String getUrl()`
- `void setUrl(String url)`
- `String getDescription()`
- `void setDescription(String description)`
- `boolean isRestrict()`
- `void setRestrict(boolean restrict)`
- `long getFollowers_count()`
- `void setFollowers_count(long followers_count)`
- `long getFriends_count()`
- `void setFriends_count(long friends_count)`
- `long getListed_count()`
- `void setListed_count(long listed_count)`
- `String getCreated_at()`
- `void setCreated_at(String created_at)`
- `long getFavourites_count()`
- `void setFavourites_count(long favourites_count)`
- `long getUtc_offset()`
- `void setUtc_offset(long utc_offset)`
- `String getTime_zone()`
- `void setTime_zone(String time_zone)`
- `boolean isGeo_enabled()`
- `void setGeo_enabled(boolean geo_enabled)`
- `boolean isVerified()`
- `void setVerified(boolean verified)`
- `long getStatuses_count()`
- `void setStatuses_count(long statuses_count)`
- `String getLang()`
- `void setLang(String lang)`
- `boolean isContributors_enabled()`
- `void setContributors_enabled(boolean contributors_enabled)`
- `boolean isIs_translator()`
- `void setIs_translator(boolean is_translator)`
- `String getProfile_image_url()`
- `void setProfile_image_url(String profile_image_url)`
- `String getStatus_created_at()`
- `void setStatus_created_at(String status_created_at)`
- `String getStatus_text()`
- `void setStatus_text(String status_text)`
- `long getStatus_retweet_count()`
- `void setStatus_retweet_count(long status_retweet_count)`
- `float getRatio()`
- `void setRatio(float ratio)`
- `boolean isOverflow()`
- `void setOverflow(boolean overflow)`
- `String toString()`
- `String showProfile()`

