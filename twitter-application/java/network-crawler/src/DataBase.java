import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DataBase
{
    private String url = System.getenv("JDBC_URL");
    private String userdb = System.getenv("DB_USER");
    private String password = System.getenv("DB_PASSWORD");
    private User user;

    public User getUser(String id)
    {
        this.user = new User(id);
        return user;
    }

    public boolean isOnDatabase(int search_id, Long user_id)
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
            System.out.println("Database connection failed");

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
                System.out.println("Database connection failed");
            }

        }

        return false;
    }

    public int addFriendRelationship(int search_id, Long user1, Long user2)
    {
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "INSERT INTO friends (user_id, search_id, friend_id) VALUES (?, ?, ?);";
            pst = con.prepareStatement(stm);
            pst.setLong(1, user1);
            pst.setInt(2, search_id);
            pst.setLong(3, user2);

            pst.executeUpdate();

            return 1;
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

            }

        }

        return -1;
    }

    public int addFollowerRelationship(int search_id, Long user1, Long user2)
    {
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "INSERT INTO followers (user_id, search_id, follower_id) VALUES (?, ?, ?);";
            pst = con.prepareStatement(stm);
            pst.setLong(1, user1);
            pst.setInt(2, search_id);
            pst.setLong(3, user2);

            pst.executeUpdate();

            return 1;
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

            }

        }

        return -1;
    }

    public int generateNewSearch()
    {
        String date = getCurrentDate();
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "INSERT INTO searchs (date) VALUES ('"+ date +"');";
            pst = con.prepareStatement(stm);
            pst.executeUpdate();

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

            }

        }

        return -1;
    }

    public int saveProfile(int search_id)
    {
        Connection con = null;
        PreparedStatement pst = null;
        String profile = null;
        ArrayList userProfile;
        try
        {
            userProfile= user.getProfile();
            con = DriverManager.getConnection(url, userdb, password);

            boolean valid = Boolean.parseBoolean(userProfile.get(0).toString());
            if(!valid)
            {
                String stm = "INSERT INTO profiles"+ "(valid, user_id, search_id)" +
                        "VALUES (?, ?, ?);";
                pst = con.prepareStatement(stm);

                pst.setBoolean(1, valid);

                pst.setLong(2, Long.parseLong(user.getUser_id()));
                pst.setInt(3, search_id);

            }
            else
            {
                String stm = "INSERT INTO profiles"+ "(valid, user_id, search_id, name, screen_name, location, profile_image_url, description, " +
                "protected, followers_count, friends_count, created_at, favourites_count, utc_offset, time_zone, geo_enabled, verified, statuses_count, " +
                "lang, contributors_enabled, is_translator, listed_count, ratio, url, status_created_at, status_text, status_retweet_count, overflow ) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
                pst = con.prepareStatement(stm);
                pst.setBoolean(1, valid);
                pst.setLong(2, Long.parseLong(user.getUser_id()));
                pst.setInt(3, search_id);
                pst.setString(4, userProfile.get(3).toString());
                pst.setString(5, userProfile.get(4).toString());
                pst.setString(6, userProfile.get(5).toString());
                pst.setString(7, userProfile.get(6).toString());
                pst.setString(8, userProfile.get(7).toString());
                pst.setBoolean(9, Boolean.parseBoolean(userProfile.get(8).toString()));
                pst.setInt(10, Integer.parseInt(userProfile.get(9).toString()));
                pst.setInt(11, Integer.parseInt(userProfile.get(10).toString()));

                java.sql.Timestamp sqlDate1 = new java.sql.Timestamp(DataBase.twitterDateToJavaDate(userProfile.get(11).toString()).getTime());
                pst.setTimestamp(12, sqlDate1);

                pst.setInt(13, Integer.parseInt(userProfile.get(12).toString()));
                pst.setInt(14, Integer.parseInt(userProfile.get(13) == null ? "0" : userProfile.get(13).toString()));
                pst.setString(15, (String)userProfile.get(14));
                pst.setBoolean(16, (Boolean)userProfile.get(15));
                pst.setBoolean(17, (Boolean)userProfile.get(16));
                pst.setInt(18, Integer.parseInt(userProfile.get(17).toString()));
                pst.setString(19, userProfile.get(18).toString());
                pst.setBoolean(20, (Boolean)userProfile.get(19));
                pst.setBoolean(21, (Boolean)userProfile.get(20));
                pst.setInt(22, Integer.parseInt(userProfile.get(21).toString()));
                pst.setFloat(23, Float.parseFloat(userProfile.get(26).toString()));
                pst.setString(24, (String)userProfile.get(22));

                java.sql.Timestamp sqlDate2 = new java.sql.Timestamp(DataBase.twitterDateToJavaDate(userProfile.get(23).toString()).getTime());
                pst.setTimestamp(25, sqlDate2);

                pst.setString(26, userProfile.get(24).toString());
                pst.setInt(27, Integer.parseInt(userProfile.get(25).toString()));
                pst.setBoolean(28, Boolean.parseBoolean(userProfile.get(27).toString()));
            }

            pst.executeUpdate();

            con.close();

            return 1;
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

            }

        }

        return -1;
    }

    private String getCurrentDate()
    {
        String timestamp = null;
        Date date = new Date();
        DateFormat sdfSource = new SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy", Locale.US);
        sdfSource.setTimeZone(TimeZone.getTimeZone("GMT"));
        timestamp = new SimpleDateFormat("yyyy-MM-dd HH:m:ssZ").format(date);

        return timestamp;
    }

    public static String twitterFormatToTimeStamp(String dateText) {

        String timestamp = null;

        try {

            Date date;
            DateFormat sdfSource = new SimpleDateFormat("EEE MMM dd HH:mm:ss Z yyyy", Locale.US);
            sdfSource.setTimeZone(TimeZone.getTimeZone("GMT"));

            date = sdfSource.parse(dateText);

            System.out.println("--" + sdfSource.format(date));
            timestamp = new SimpleDateFormat("yyyy-MM-dd h:m:ssZ").format(date);

        } catch (ParseException e) {

            e.printStackTrace();
        }
        return timestamp;
    }

    /** Assign the next hop distance in the current search. */
    public void updateDistance(int search_id, Long id, Long follower_id )
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "update profiles set dist=COALESCE((select dist from profiles where search_id=" + search_id + " and user_id="+ id  +"),0)+1 where user_id=" + follower_id + " and search_id="+ search_id+";";
            pst = con.prepareStatement(stm);
            pst.executeUpdate();

            con.close();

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

            }

        }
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
