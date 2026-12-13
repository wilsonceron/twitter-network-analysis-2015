import java.io.BufferedReader;
import java.io.InputStreamReader;
import oauth.signpost.OAuthConsumer;
import oauth.signpost.commonshttp.CommonsHttpOAuthConsumer;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/** Parse stream events and persist their related entities. */
public class Stream extends Thread {

    public long Messages = 0;
    public long Bytes = 0;
    private String accessToken = "";
    private String accessSecret = "";
    private String consumerKey = "";
    private String consumerSecret = "";
    private String feedUrl;
    private String params;

    boolean isRunning = true;
    private JSONObject jsonObject  = null;
    private JSONParser parser = null;
    private int search_id;
    private DataBase dataBase ;
    private boolean debug;

    public Stream() {

    }

    public void run() {

        while (isRunning)
        {
            try {
                User user;
                Tweet tweet;
                dataBase = new DataBase();
                accessToken = dataBase.getAccessToken();
                accessSecret = dataBase.getAccessSecret();
                consumerKey =  dataBase.getConsumerKey();
                consumerSecret = dataBase.getConsumerSecret();
                params = dataBase.getParams();
                feedUrl ="https://stream.twitter.com/1.1/statuses/filter.json?"+params;

                OAuthConsumer consumer = new CommonsHttpOAuthConsumer(
                        consumerKey, consumerSecret);
                consumer.setTokenWithSecret(accessToken, accessSecret);
                HttpGet request = new HttpGet(feedUrl);
                consumer.sign(request);

                DefaultHttpClient client = new DefaultHttpClient();
                HttpResponse response = client.execute(request);

                if(response.getStatusLine().getStatusCode()==401)
                {
                    System.out.println("Invalid credentials");

                }
                else
                {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(response.getEntity().getContent()));

                    search_id = dataBase.getLastSearchID();
                    while (true && search_id > 0)
                    {
                        String line = reader.readLine();

                        if (line == null)
                            break;
                        if (line.length() > 0)
                        {
                            if(debug)
                            {
                                System.out.println();
                                System.out.println("----------------------------------------------------------");
                                System.out.println("Record read");
                                System.out.println("----------------------------------------------------------");
                                System.out.println();
                            }

                            parser = new JSONParser();
                            JSONObject jsonProfile = null;

                            jsonObject = (JSONObject) parser.parse(line);
                            if (jsonObject != null )
                            {

                                jsonProfile = (JSONObject) parser.parse(jsonObject.get("user").toString());
                                user = createUser(jsonProfile);

                                if(debug)
                                    System.out.println(user.showProfile());

                                tweet = createTweet(jsonObject,user.getUser_id());
                                testTweet(user,tweet);

                                if(debug)
                                {
                                    System.out.println();
                                    System.out.println(tweet.showTweet());
                                }

                            }
                        }
                    }
                    if(search_id==0)
                        System.out.println("search_id not found!");
                }

            } catch (Exception e)
            {
                e.printStackTrace();

                System.out.println("\nWaiting for connection...");

                try { Thread.sleep(5000); } catch (Exception e2) { }

            }

        }
    }

    private void testTweet(User user, Tweet tweet) {
        if(!tweet.getTweet_id().equals("-1") && !dataBase.isTweetOnDataBase(search_id, tweet.getTweet_id()))
        {
            System.out.print("Saving  user("+user.getUser_id()+") profile...");
            dataBase.saveUser(search_id, user);
            System.out.print("Saving tweet("+tweet.getTweet_id()+")...");
            dataBase.saveTweet(search_id, tweet);

            if(tweet.isMention())
            {
                String[] user_mentionsArray;
                user_mentionsArray= tweet.getUser_mentions().split(" ");
                for (String o : user_mentionsArray)
                {
                    String key = (String) o;
                    System.out.print("Saving mention...");
                    dataBase.saveMentions(tweet.getTweet_id(),key);
                }

            }
            if(tweet.isHashtag())
            {
                String[] hashTagArray;
                hashTagArray = tweet.getHashtags().split(" ");
                for (String o : hashTagArray)
                {
                    int hashtag_id = dataBase.getHashTagId(o);
                    System.out.print("Saving hashtag...");
                    dataBase.saveTweetHashTag(tweet.getTweet_id(),hashtag_id);
                }

            }
        }

    }

    /** Map a JSON status to the post, location and entity fields. */
    private Tweet createTweet(JSONObject jsonObject,String user_id) throws ParseException
    {
        Tweet tweet;
        Place place;

        tweet = new Tweet(jsonObject.get("id").toString());
        tweet.setUser_id(user_id);
        tweet.setCreated_at(jsonObject.get("created_at").toString());
        tweet.setText(jsonObject.get("text")==null ? "" : jsonObject.get("text").toString());
        tweet.setSource(jsonObject.get("source")==null ? "" : jsonObject.get("source").toString());
        tweet.setTruncated(Boolean.parseBoolean(jsonObject.get("truncated").toString()));
        tweet.setIn_reply_to_status_id(jsonObject.get("in_reply_to_status_id")==null ? "0" : jsonObject.get("in_reply_to_status_id").toString());
        tweet.setIn_reply_to_user_id(jsonObject.get("in_reply_to_user_id")==null ? "0" : jsonObject.get("in_reply_to_user_id").toString());
        tweet.setIn_reply_to_screen_name(jsonObject.get("in_reply_to_screen_name")==null ? "" :jsonObject.get("in_reply_to_screen_name").toString());

        String coordinatesText = "";
        if (jsonObject.get("coordinates") != null && jsonObject.get("geo") != "")
        {

            String coordinates = jsonObject.get("coordinates").toString();
            coordinatesText = coordinates.substring(coordinates.indexOf("[") + 1,coordinates.indexOf("]"));
            String [] latLong = coordinatesText.split(",");
            tweet.setLatitude(Float.parseFloat(latLong[1]));
            tweet.setLongitude(Float.parseFloat(latLong[0]));

            tweet.setCoordinates(true);
        }
        else
            tweet.setCoordinates(false);

        String hashtags = "";
        String user_mentions="";
        if (jsonObject.get("entities") != null  && jsonObject.get("entities") != "")
        {

            JSONObject jsonEntities = null;
            jsonEntities = (JSONObject) parser.parse(jsonObject.get("entities").toString());

            if (jsonEntities.get("hashtags") != null    && jsonEntities.get("hashtags") != "")
            {
                JSONArray array = (JSONArray) parser.parse(jsonEntities.get("hashtags").toString());
                if(!array.isEmpty())
                {
                    tweet.setHashtag(true);
                    for (Object o : array) {
                        JSONObject key = (JSONObject) o;
                        hashtags += key.get("text").toString().toLowerCase()+ " ";

                        if(debug)
                            System.out.println("hash tags " + hashtags);
                    }
                }
                else
                    tweet.setHashtag(false);
            }

            if (jsonEntities.containsKey("user_mentions"))
            {
                if (jsonEntities.get("user_mentions") != null   && jsonEntities.get("user_mentions") != "")
                {
                    JSONArray user_mentionsArray = (JSONArray) parser.parse(jsonEntities.get("user_mentions").toString());

                    if(!user_mentionsArray.isEmpty())
                    {
                        tweet.setMention(true);
                        for (Object o : user_mentionsArray)
                        {
                            JSONObject key = (JSONObject) o;
                            String m=key.get("id").toString();
                            user_mentions +=m+" ";

                        }
                        if(debug)
                        System.out.println("User_mentions: "+user_mentions);
                    }
                    else
                        tweet.setMention(false);
                    tweet.setUser_mentions(user_mentions);

                }

            }

        }
        tweet.setHashtags(hashtags);

        tweet.setFavorited( Boolean.parseBoolean(jsonObject.get("favorited").toString()));
        tweet.setRetweeted(Boolean.parseBoolean(jsonObject.get("retweeted").toString()));

        if (jsonObject.containsKey("retweeted_status"))
        {
            User user_rt;
            Tweet tweet_rt;

            tweet.setRt(true);
            JSONObject jsonRetweeted_status = null;

            jsonRetweeted_status = (JSONObject) parser.parse(jsonObject.get("retweeted_status").toString());

            JSONObject jsonRetweeted_user = null;
            jsonRetweeted_user = (JSONObject) parser.parse(jsonRetweeted_status.get("user").toString());

            user_rt=createUser(jsonRetweeted_user);

            tweet_rt=createTweet(jsonRetweeted_status,user_rt.getUser_id());

            if(!tweet_rt.getTweet_id().equals("-1"))
            {
                testTweet(user_rt,tweet_rt);
            }

            tweet.setRT_tweet_id(tweet_rt.getTweet_id());

        }

        if (jsonObject.containsKey("place"))
        {

            if (jsonObject.get("place") != null && jsonObject.get("place") != "")
            {
                JSONObject jsonPlace = null;

                jsonPlace = (JSONObject) parser.parse(jsonObject.get("place").toString());

                place = new Place(jsonPlace.get("id").toString());
                place.setPlace_type(jsonPlace.get("place_type").toString());
                place.setName(jsonPlace.get("name").toString());
                place.setFull_name(jsonPlace.get("full_name").toString());
                place.setCountry(jsonPlace.get("country").toString());
                place.setCountry_code(jsonPlace.get("country_code").toString());
                place.setUrl(jsonPlace.get("url").toString());

                JSONObject jsonBounding_box = null;
                jsonBounding_box = (JSONObject) parser.parse(jsonPlace.get("bounding_box").toString());

                place.setPlace_type(jsonBounding_box.get("type").toString());

                String coordinates= jsonBounding_box.get("coordinates").toString();
                coordinates=coordinates.replaceAll("\\[", "").replaceAll("\\]", "");

                place.setCoordinates(coordinates);
                tweet.setPlace_id(place.getId());
                if(place.getName().equals("Brazil"))
                tweet.setTweet_id("-1");
                else
                dataBase.savePlace(place);

            }
        }
        tweet.setLang(jsonObject.get("lang")==null ? "" :jsonObject.get("lang").toString());

        return tweet;
    }

    /** Map the profile embedded in a stream event. */
    private User createUser(JSONObject jsonProfile) throws ParseException
    {
        User user;
        int max_overflow = 20000;
        user = new User(jsonProfile.get("id").toString());
        user.setValid(true);

        user.setName(jsonProfile.get("name") == null ? "": jsonProfile.get("name").toString());
        user.setScreen_name(jsonProfile.get("screen_name") == null ? "": jsonProfile.get("screen_name").toString());

        user.setLocation(jsonProfile.get("location") == null ? "" : jsonProfile.get("location").toString());
        user.setUrl( jsonProfile.get("url") == null ? "" : jsonProfile.get("url").toString());
        user.setDescription(jsonProfile.get("description") == null ? "" : jsonProfile.get("description").toString());
        user.setRestrict(Boolean.parseBoolean(jsonProfile.get("protected").toString()));
        user.setFollowers_count( Long.parseLong(jsonProfile.get("followers_count").toString()));
        user.setFriends_count(Long.parseLong(jsonProfile.get("friends_count").toString()));
        user.setListed_count(Long.parseLong(jsonProfile.get("listed_count").toString()));
        user.setCreated_at(jsonProfile.get("created_at").toString());
        user.setFavourites_count(Long.parseLong(jsonProfile.get("favourites_count").toString()));
        user.setUtc_offset(jsonProfile.get("utc_offset") == null ? 0 : Long.parseLong(jsonProfile.get("utc_offset").toString()));
        user.setTime_zone(jsonProfile.get("time_zone")== null ? "" : jsonProfile.get("time_zone").toString());
        user.setGeo_enabled(Boolean.parseBoolean(jsonProfile.get("geo_enabled").toString()));
        user.setVerified(Boolean.parseBoolean(jsonProfile.get("verified").toString()));
        user.setStatuses_count(Long.parseLong(jsonProfile.get("statuses_count").toString()));
        user.setLang( jsonProfile.get("lang")== null ? "" :jsonProfile.get("lang").toString());
        user.setContributors_enabled(Boolean.parseBoolean(jsonProfile.get("contributors_enabled").toString()));
        user.setIs_translator(Boolean.parseBoolean(jsonProfile.get("is_translator").toString()));
        user.setProfile_image_url(jsonProfile.get("profile_image_url")==null ? "" :jsonProfile.get("profile_image_url").toString());

        boolean restrict = Boolean.parseBoolean(jsonProfile.get("protected").toString());
        boolean test_contribution = Boolean.parseBoolean(jsonProfile.get("contributors_enabled").toString());

        if (restrict && (test_contribution == true) && (user.getStatuses_count()> 0)) {
            JSONParser parser = new JSONParser();
            JSONObject jsonStatus = null;

            jsonStatus = (JSONObject) parser.parse(jsonProfile.get("status").toString());

            user.setStatus_created_at(jsonStatus.get("created_at").toString());

            user.setStatus_text(jsonStatus.get("text").toString());

            user.setStatus_retweet_count(Long.parseLong(jsonStatus.get("retweet_count").toString()));

        } else {

            System.out.println();

            user.setStatus_created_at("");

            user.setStatus_text("");

            user.setStatus_retweet_count(0);
        }
        long a = user.getFollowers_count();
        long b = user.getFriends_count();
        float ratio;
        if(b != 0)
            ratio =  (float)a / (float)b;
        else
            ratio = 0;

        user.setRatio(ratio);

        if (a > max_overflow || b > max_overflow)
            user.setOverflow(true);

        return user;

    }

}
