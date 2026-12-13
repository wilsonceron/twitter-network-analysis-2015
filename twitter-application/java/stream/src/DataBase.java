import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** PostgreSQL operations for this standalone collector. */
public class DataBase
{

    private String url;
    private String userdb ;
    private String password;

    private String accessToken;
    private String accessSecret;
    private String consumerKey;
    private String consumerSecret;
    private String params;

    private boolean debug;

    public String getParams() {
        return params;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getAccessSecret() {
        return accessSecret;
    }

    public String getConsumerKey() {
        return consumerKey;
    }

    public String getConsumerSecret() {
        return consumerSecret;
    }

    DataBase()
    {
        readConfig();
    }

    /** Read settings from the process environment without logging values. */
    private void readConfig() {
        consumerKey = java.util.Objects.requireNonNull(System.getenv("CONSUMER_KEY"), "Missing CONSUMER_KEY");
        consumerSecret = java.util.Objects.requireNonNull(System.getenv("CONSUMER_SECRET"), "Missing CONSUMER_SECRET");
        accessToken = java.util.Objects.requireNonNull(System.getenv("ACCESS_TOKEN"), "Missing ACCESS_TOKEN");
        accessSecret = java.util.Objects.requireNonNull(System.getenv("ACCESS_SECRET"), "Missing ACCESS_SECRET");
        url = java.util.Objects.requireNonNull(System.getenv("JDBC_URL"), "Missing JDBC_URL");
        userdb = java.util.Objects.requireNonNull(System.getenv("DB_USER"), "Missing DB_USER");
        password = java.util.Objects.requireNonNull(System.getenv("DB_PASSWORD"), "Missing DB_PASSWORD");
        params = java.util.Objects.requireNonNull(System.getenv("STREAM_FILTER"), "Missing STREAM_FILTER");
    }

    public boolean saveMentions(String mtweet_id, String user_mention_id)
    {
        if(!isMentionOnDatabase(mtweet_id, user_mention_id))
        {
            saveMentionsOnDataBase(mtweet_id, user_mention_id);
            return true;
        }
        return false;
    }

    public boolean saveUser(int search_id, User user)
    {
        if(!isUserOnDatabase(search_id, user.getUser_id()))
        {
            saveUserProfileOnDataBase(search_id, user);
            return true;
        }
        return false;
    }

    public boolean saveTweet(int search_id, Tweet tweet)
    {
        if(!isTweetOnDataBase(search_id, tweet.getTweet_id()))
        {
            saveTweetOnDataBase(search_id, tweet);
            return true;
        }
            return false;
    }

    public boolean saveTweetHashTag(String tweet_id, int hashtag_id)
    {
        if(!isTweetHashTagOnDataBase(tweet_id, hashtag_id))
        {
            saveTweetHashTagOnDataBase(tweet_id, hashtag_id);
            return true;
        }
            return false;
    }

    public boolean savePlace(Place place)
    {
        if(!isPlaceOnDataBase(place.getId()))
        {
            savePlaceOnDataBase(place);
            return true;
        }
        return false;
    }

    private boolean isTweetHashTagOnDataBase(String tweet_id,int  hashtag_id)
    {
        Connection con = null;
        PreparedStatement pst = null;
        boolean exists = false;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "SELECT thtweet_id FROM tweetsHashtags WHERE thtweet_id = '" + tweet_id + "' AND thhashtag_id ='"+hashtag_id+"' ;";
            pst = con.prepareStatement(stm);
            ResultSet rs = pst.executeQuery();

            exists = rs.next();

            con.close();

            return exists;

        }
        catch (SQLException ex)
        {
            System.out.println("Could not connect to database");

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("Could not connect to database");
            }

        }

        return false;
    }

    private boolean isUserOnDatabase(int search_id, String user_id)
    {
        Connection con = null;
        PreparedStatement pst = null;
        boolean exists = false;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "SELECT user_id FROM profiles WHERE user_id = '" + user_id + "' AND search_id = '" + search_id + "';";
            pst = con.prepareStatement(stm);
            ResultSet rs = pst.executeQuery();

            exists = rs.next();

            con.close();

            return exists;

        }
        catch (SQLException ex)
        {
            System.out.println("Could not connect to database");

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("Could not connect to database");
            }

        }

        return false;
    }
    public boolean isTweetOnDataBase(int search_id, String tweet_id)
    {
        Connection con = null;
        PreparedStatement pst = null;
        boolean exists = false;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "SELECT tweet_id FROM tweets WHERE tweet_id = '" + tweet_id + "' AND search_id ='"+search_id+"' ;";
            pst = con.prepareStatement(stm);
            ResultSet rs = pst.executeQuery();

            exists = rs.next();

            con.close();

            return exists;

        }
        catch (SQLException ex)
        {
            System.out.println("Could not connect to database");

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("Could not connect to database");
            }

        }

        return false;
    }
    public int saveMentionsOnDataBase(String tweet_id, String user_mention) {
        Connection con = null;
        PreparedStatement pst = null;
        try
        {
            con = DriverManager.getConnection(url, userdb, password);

                String stm = "INSERT INTO mentions"+ " (mtweet_id,user_mention_id) " +
                "VALUES (?,?);";
                pst = con.prepareStatement(stm);
                pst.setLong(1, Long.parseLong(tweet_id));
                pst.setLong(2, Long.parseLong(user_mention));

            pst.executeUpdate();

            con.close();

            return 1;
        }
        catch (SQLException ex)
        {
            System.out.println("SAVE_MENTIONS"+ex.getMessage());

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("SAVE_MENTIONS2"+ex.getMessage());
            }

        }

        return -1;

    }

    public boolean isMentionOnDatabase(String mtweet_id,String user_mention_id)
    {
        Connection con = null;
        PreparedStatement pst = null;
        boolean exists = false;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "SELECT mtweet_id  from mentions WHERE mtweet_id = '" +mtweet_id + "' AND user_mention_id ='"+user_mention_id+"' ;";
            pst = con.prepareStatement(stm);
            ResultSet rs = pst.executeQuery();

            exists = rs.next();

            con.close();

            return exists;

        }
        catch (SQLException ex)
        {
            System.out.println("Could not connect to database");

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("Could not connect to database");
            }

        }

        return false;
    }

    private boolean isPlaceOnDataBase(String place_id)
    {
        Connection con = null;
        PreparedStatement pst = null;
        boolean exists = false;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "SELECT place_id FROM places WHERE place_id = '" + place_id + "' ;";
            pst = con.prepareStatement(stm);
            ResultSet rs = pst.executeQuery();

            exists = rs.next();

            con.close();

            return exists;

        }
        catch (SQLException ex)
        {
            System.out.println("Could not connect to database");

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("Could not connect to database");
            }

        }

        return false;
    }

    public int getLastSearchID()
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT MAX(search_id) FROM searchs;");
            ResultSet rs = pst.executeQuery();
            rs.next();
            con.close();

            return rs.getInt(1);

        }
        catch (SQLException ex)
        {
            System.out.println(ex.getMessage());

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }
            }
            catch (SQLException ex)
            {
                System.out.println(ex.getMessage());
            }

        }
        return -1;
    }

    public int getHashTagId(String hashtag)
    {
        Connection con = null;
        PreparedStatement pst = null;
        boolean exists = false;
        int hashtag_id;
        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "SELECT hashtag_id FROM hashtags WHERE hashtag='"+hashtag+"';";
            pst = con.prepareStatement(stm);
            ResultSet rs = pst.executeQuery();

            exists = rs.next();
            if(exists)
                hashtag_id = rs.getInt(1);
            else
            {

                stm = "INSERT INTO hashtags (hashtag) VALUES ('"+ hashtag +"');";
                pst = con.prepareStatement(stm);
                pst.executeUpdate();

                stm="SELECT hashtag_id FROM hashtags WHERE hashtag='"+hashtag+"';";
                pst = con.prepareStatement(stm);
                rs = pst.executeQuery();
                rs.next();
                hashtag_id= rs.getInt(1);

            }

            return hashtag_id;

        }  catch (SQLException ex)
        {
            System.out.println(ex.getMessage());

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    private int saveTweetOnDataBase(int search_id, Tweet tweet)
    {
        Connection con = null;
        PreparedStatement pst = null;
        try
        {
            con = DriverManager.getConnection(url, userdb, password);

                String stm = "INSERT INTO tweets"+ " (tweet_id, created_at, text, source, truncated, in_reply_to_status_id, in_reply_to_user_id, "+
                "in_reply_to_screen_name, coordinates, latitude, longitude, mention, user_mentions,hashtag,hashtags, favorited, retweeted,rt,rt_tweet_id,tplace_id,lang,search_id,tuser_id) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
                pst = con.prepareStatement(stm);

                pst.setLong(1, Long.parseLong(tweet.getTweet_id()));
                java.sql.Timestamp sqlDate1 = new java.sql.Timestamp(DataBase.twitterDateToJavaDate(tweet.getCreated_at()).getTime());
                pst.setTimestamp(2, sqlDate1);

                if(tweet.getText().equals(""))
                    pst.setNull(3, java.sql.Types.VARCHAR);
                else
                    pst.setString(3, tweet.getText());

                if(tweet.getSource().equals(""))
                    pst.setNull(4, java.sql.Types.VARCHAR);
                else
                    pst.setString(4, tweet.getSource());

                pst.setBoolean(5, tweet.isTruncated());

                if(Long.parseLong(tweet.getIn_reply_to_status_id())==0)
                    pst.setNull(6, java.sql.Types.INTEGER);
                else
                    pst.setLong(6, Long.parseLong(tweet.getIn_reply_to_status_id()));

                if(Long.parseLong(tweet.getIn_reply_to_user_id())==0)
                    pst.setNull(7, java.sql.Types.INTEGER);
                else
                pst.setLong(7, Long.parseLong(tweet.getIn_reply_to_user_id()));

                if(tweet.getIn_reply_to_screen_name().equals(""))
                    pst.setNull(8, java.sql.Types.VARCHAR);
                else
                    pst.setString(8, tweet.getIn_reply_to_screen_name());

                pst.setBoolean(9, tweet.isCoordinates());

                if(tweet.isCoordinates())
                {
                    pst.setFloat(10, tweet.getLatitude()) ;
                    pst.setFloat(11, tweet.getLongitude());
                }
                else
                {
                    pst.setNull(10, java.sql.Types.FLOAT);
                    pst.setNull(11, java.sql.Types.FLOAT);
                }
                pst.setBoolean(12, tweet.isMention());
                if(tweet.isMention())
                {
                    pst.setString(13, tweet.getUser_mentions());
                }
                else
                {
                    pst.setNull(13, java.sql.Types.VARCHAR);
                }

                pst.setBoolean(14, tweet.isHashtag());
                if(tweet.isHashtag())
                {
                    pst.setString(15, tweet.getHashtags());
                }
                else
                {
                    pst.setNull(15, java.sql.Types.VARCHAR);
                }
                pst.setBoolean(16, tweet.isFavorited());
                pst.setBoolean(17, tweet.isRetweeted());
                pst.setBoolean(18, tweet.isRt());
                if(tweet.isRt())
                pst.setLong(19, Long.parseLong(tweet.getRT_tweet_id()));
                else
                    pst.setNull(19, java.sql.Types.INTEGER);

                pst.setString(20, tweet.getPlace_id());
                pst.setString(21, tweet.getLang());
                pst.setLong(22, search_id);
                pst.setLong(23, Long.parseLong(tweet.getUser_id()));
            pst.executeUpdate();

            con.close();

            return 1;
        }
        catch (SQLException ex)
        {
            System.out.println("SAVE_TWEET "+ex.getMessage());

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("SAVE_TWEET2"+ex.getMessage());
            }

        }

        return -1;
    }

    private int saveTweetHashTagOnDataBase(String tweet_id, int hashtag_id) {
        Connection con = null;
        PreparedStatement pst = null;
        try
        {
            con = DriverManager.getConnection(url, userdb, password);

                String stm = "INSERT INTO tweetsHashtags"+ " (thtweet_id,thhashtag_id) " +
                "VALUES (?,?);";
                pst = con.prepareStatement(stm);
                pst.setLong(1, Long.parseLong(tweet_id));
                pst.setInt(2, hashtag_id);

            pst.executeUpdate();

            con.close();

            return 1;
        }
        catch (SQLException ex)
        {
            System.out.println("SAVE_MENTIONS"+ex.getMessage());

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("SAVE_MENTIONS2"+ex.getMessage());
            }

        }

        return -1;

    }

    private int savePlaceOnDataBase(Place place)
    {
        Connection con = null;
        PreparedStatement pst = null;
        try
        {
            con = DriverManager.getConnection(url, userdb, password);

                String stm = "INSERT INTO places"+ "(place_id, place_type, name, full_name, country," +
                " country_code,url, coordinates) " +
                "VALUES (?,?,?,?,?,?,?,?);";
                pst = con.prepareStatement(stm);
                pst.setString(1, place.getId());
                pst.setString(2,place.getPlace_type());
                pst.setString(3,place.getName());
                pst.setString(4,place.getFull_name());
                pst.setString(5,place.getCountry());
                pst.setString(6,place.getCountry_code());
                pst.setString(7,place.getUrl());
                pst.setString(8,place.getCoordinates());

            pst.executeUpdate();

            con.close();

            return 1;
        }
        catch (SQLException ex)
        {
            System.out.println("SAVE_PLACE"+ex.getMessage());

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("SAVE_PLACE2"+ex.getMessage());
            }

        }

        return -1;
    }

    private int saveUserProfileOnDataBase(int search_id, User user)
    {
        Connection con = null;
        PreparedStatement pst = null;
        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            if(!user.isValid())
            {
                String stm = "INSERT INTO profiles"+ "(valid, user_id, search_id)" +
                        "VALUES (?, ?, ?);";
                pst = con.prepareStatement(stm);

                pst.setBoolean(1, user.isValid());

                pst.setLong(2, Long.parseLong(user.getUser_id()));
                pst.setLong(3, search_id);

            }
            else
            {
                String stm = "INSERT INTO profiles"+ "(valid, user_id, search_id, name, screen_name, location, profile_image_url, description, " +
                "protected, followers_count, friends_count, created_at, favourites_count, utc_offset, time_zone, geo_enabled, verified, statuses_count, " +
                "lang, contributors_enabled, is_translator, listed_count, ratio, url, status_created_at, status_text, status_retweet_count, overflow ) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
                if(debug)
                    System.out.println(stm);
                pst = con.prepareStatement(stm);
                pst.setBoolean(1, user.isValid());
                pst.setLong(2, Long.parseLong(user.getUser_id()));
                pst.setLong(3, search_id);

                if(user.getName().equals(""))
                    pst.setNull(4, java.sql.Types.VARCHAR);
                else
                pst.setString(4, user.getName());

                if(user.getScreen_name().equals(""))
                    pst.setNull(5, java.sql.Types.VARCHAR);
                else
                    pst.setString(5, user.getScreen_name());

                if(user.getLocation().equals(""))
                    pst.setNull(6, java.sql.Types.VARCHAR);
                else
                    pst.setString(6, user.getLocation());

                if(user.getProfile_image_url().equals(""))
                    pst.setNull(7, java.sql.Types.VARCHAR);
                else
                    pst.setString(7, user.getProfile_image_url());

                if(user.getDescription().equals(""))
                    pst.setNull(8, java.sql.Types.VARCHAR);
                else
                    pst.setString(8, user.getDescription());

                pst.setBoolean(9, user.isRestrict());
                pst.setLong(10, user.getFollowers_count());
                pst.setLong(11, user.getFriends_count());

                java.sql.Timestamp sqlDate1 = new java.sql.Timestamp(DataBase.twitterDateToJavaDate(user.getCreated_at()).getTime());
                pst.setTimestamp(12, sqlDate1);

                pst.setLong(13, user.getFavourites_count());

                if(user.getUtc_offset()==0)
                    pst.setNull(14, java.sql.Types.INTEGER);
                else
                    pst.setLong(14, user.getUtc_offset());

                if(user.getTime_zone().equals(""))
                    pst.setNull(15, java.sql.Types.VARCHAR);
                else
                    pst.setString(15, user.getTime_zone());

                pst.setBoolean(16, user.isGeo_enabled());
                pst.setBoolean(17, user.isVerified());
                pst.setLong(18, user.getStatuses_count());

                if(user.getLang().equals(""))
                    pst.setNull(19, java.sql.Types.VARCHAR);
                else
                    pst.setString(19, user.getLang());

                pst.setBoolean(20, user.isContributors_enabled());
                pst.setBoolean(21, user.isIs_translator());
                pst.setLong(22, user.getListed_count());
                pst.setFloat(23, user.getRatio());

                if(user.getUrl().equals(""))
                    pst.setNull(24, java.sql.Types.VARCHAR);
                else
                    pst.setString(24, user.getUrl());

                if(user.getStatus_created_at().equals(""))
                    pst.setNull(25, java.sql.Types.TIMESTAMP);
                else{
                    java.sql.Timestamp sqlDate2 = new java.sql.Timestamp(DataBase.twitterDateToJavaDate(user.getStatus_created_at()).getTime());
                    pst.setTimestamp(25, sqlDate2);
                }

                if( user.getStatus_text().equals(""))
                    pst.setNull(26, java.sql.Types.VARCHAR);
                else
                    pst.setString(26, user.getStatus_text());

                if(user.getStatus_retweet_count()==0)
                    pst.setNull(27, java.sql.Types.INTEGER);
                else
                    pst.setLong(27, user.getStatus_retweet_count());

                pst.setBoolean(28, user.isOverflow());
            }

            pst.executeUpdate();

            con.close();

            return 1;
        }
        catch (SQLException ex)
        {
            System.out.println("USER_PROFILE"+ex.getMessage());

        }
        finally
        {

            try
            {
                if (pst != null)
                {
                    pst.close();
                }
                if (con != null)
                {
                    con.close();
                }

            }
            catch (SQLException ex)
            {
                System.out.println("USER_PROFILE2"+ex.getMessage());
            }

        }

        return -1;
    }

    public static Date twitterDateToJavaDate(String dateText)
    {
        Date date = null;

        try {

            DateFormat sdfSource = new SimpleDateFormat(
                    "EEE MMM dd HH:mm:ss Z yyyy", Locale.US);
            sdfSource.setTimeZone(TimeZone.getTimeZone("GMT"));

            date = sdfSource.parse(dateText);

        } catch (ParseException e) {

            e.printStackTrace();
        }
        return date;
    }

}
