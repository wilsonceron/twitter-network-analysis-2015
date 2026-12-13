import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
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

    public Timestamp getLastSearchDate()
    {

        Connection con = null;
        PreparedStatement pst = null;

        try
        {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT date  FROM searchs where " +
                    "search_id=(SELECT MAX(search_id) from searchs);");
            ResultSet rs = pst.executeQuery();
            rs.next();
            con.close();

            return rs.getTimestamp(1);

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
                System.out.println(ex.getMessage());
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

}
