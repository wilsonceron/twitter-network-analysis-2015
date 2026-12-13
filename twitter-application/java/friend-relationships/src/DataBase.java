import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;

/** PostgreSQL operations for this standalone collector. */
public class DataBase
{
    private String url = System.getenv("JDBC_URL");
    private String userdb = System.getenv("DB_USER");
    private String password = System.getenv("DB_PASSWORD");

    public int copyIntoFriends(String csvFilePath) {
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        FileReader fr = null;

        try {

            con = DriverManager.getConnection(url, userdb, password);

            CopyManager cm = new CopyManager((BaseConnection) con);

            fr = new FileReader(csvFilePath);
            cm.copyIn("COPY twitter.friends(search_id, user_id, friend_id)  FROM STDIN WITH DELIMITER ','", fr);

        } catch (SQLException e) {
            System.out.println("Could not connect to database");
        } catch (IOException ex) {
            System.out.println("Could not open file: "
                    + csvFilePath);
        } finally {

            try {
                if (rs != null) {
                    rs.close();
                }
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }
                if (fr != null) {
                    fr.close();
                }

            } catch (SQLException e) {
                System.out.println("Could not connect to database");
            } catch (IOException ex) {
                System.out.println("Could not open file: "
                        + csvFilePath);
            }
        }

        return -1;
    }

    public int addFriendRelationship(int search_id, Long user1, Long user2)
    {
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "INSERT INTO friends (user_id, search_id, friend_id) "+
            "SELECT "+user1+", "+search_id+", "+user2+"  WHERE NOT EXISTS (SELECT 1 FROM friends "+
            "WHERE user_id = "+user1+" AND search_id = "+search_id+" AND friend_id="+user2+" );";

            pst = con.prepareStatement(stm);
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
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    public int setFriends(int search_id, long user_id,boolean enable)
    {
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "UPDATE profiles SET friends = '"+enable+"' WHERE user_id = '"+user_id+"' and search_id='"+search_id+"';";

            pst = con.prepareStatement(stm);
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
                System.out.println(ex.getMessage());
            }

        }

        return -1;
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
    public int getFirstUser_id(int search_id)
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT min(t_id) FROM tweets where search_id='"+search_id+"';");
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

    public int getNextUser_id(int t_id, int search_id)
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT t_id FROM tweets WHERE search_id="+search_id+" and t_id > "+t_id+" ORDER BY t_id LIMIT 1;");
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

    public int getLastUser_id(int search_id)
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT MAX(t_id) FROM tweets WHERE search_id='"+search_id+"';");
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

    public long getUser(long t_id, int search_id)
    {
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("select tuser_id from tweets where t_id="+t_id+" and search_id='"+search_id+"';");

            ResultSet rs = pst.executeQuery();
            boolean test =rs.next();
            con.close();
            if(test==false)
                return -1;
            long user_id=rs.getLong(1);

            return user_id;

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

    public User getUserOnDatabase(long t_id, int search_id)
    {
        User user=null;
        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT profiles.user_id, profiles.valid, profiles.protected, profiles.overflow, profiles.friends FROM "+
            "twitter.profiles, twitter.tweets "+
            "WHERE profiles.user_id = tweets.tuser_id AND "+
            "tweets.search_id ='"+search_id+"'AND tweets.t_id='"+t_id+"';");
            ResultSet rs = pst.executeQuery();

            boolean test =rs.next();
            con.close();
            if(test==false)
                return null;
            long user_id=rs.getLong(1);
            user= new User(Long.toString(user_id));

            boolean valid  = rs.getBoolean(2);
            user.setValid(valid);

            boolean restrict  = rs.getBoolean(3);
            user.setRestrict(restrict);

            boolean overflow = rs.getBoolean(4);
            user.setOverflow(overflow);

            boolean friends = rs.getBoolean(5);
            user.setFriends(friends);

            return user;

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

}
