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
    private String url = System.getenv("JDBC_URL");
    private String userdb = System.getenv("DB_USER");
    private String password = System.getenv("DB_PASSWORD");

    public boolean isUserOnDatabase(int search_id, String user_id)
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

    public int getSearchID()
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

    public Long getFollower(int fo_id, int search_id)
    {
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("select follower_id  from followers where fo_id="+fo_id+" and search_id='"+search_id+"';");

            ResultSet rs = pst.executeQuery();
            boolean test =rs.next();
            con.close();
            if(test==false)
                return null;

            long friend_id=rs.getLong(1);
            return friend_id;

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

        return null;
    }

    public int getFirstFollowerId(int search_id)
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT min(fo_id) FROM followers where search_id='"+search_id+"';");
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

    public int getNextFollower_id(int fo_id, int search_id)
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT fo_id FROM followers WHERE search_id='"+search_id+"' and fo_id > "+fo_id+" order by fo_id  LIMIT 1;");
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

    public int getLastFollowerId(int search_id)
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT MAX(fo_id) FROM followers WHERE search_id='"+search_id+"';");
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

    public int saveProfile(int search_id,User user)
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
                pst = con.prepareStatement(stm);
                pst.setBoolean(1, user.isValid());
                pst.setLong(2, Long.parseLong(user.getUser_id()));
                pst.setInt(3, search_id);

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
