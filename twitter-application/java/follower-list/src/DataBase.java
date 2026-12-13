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
public class DataBase {
    private String url = System.getenv("JDBC_URL");
    private String userdb = System.getenv("DB_USER");
    private String password = System.getenv("DB_PASSWORD");

    public int copyIntoFollowers(String csvFilePath) {
        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        FileReader fr = null;

        try {

            con = DriverManager.getConnection(url, userdb, password);

            CopyManager cm = new CopyManager((BaseConnection) con);

            fr = new FileReader(csvFilePath);
            cm.copyIn("COPY twitter.followers(search_id, user_id, follower_id)  FROM STDIN WITH DELIMITER ','", fr);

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

    public boolean areFollowersOnDatabase(int search_id, String user_id,
            String follower_id) {
        Connection con = null;
        PreparedStatement pst = null;
        boolean exists = false;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "SELECT user_id FROM followers WHERE user_id = '"
                    + user_id + "' AND search_id = '" + search_id
                    + "' AND follower_id= '" + follower_id + "';";
            pst = con.prepareStatement(stm);

            ResultSet rs = pst.executeQuery();

            exists = rs.next();

            con.close();

            return exists;

        } catch (SQLException ex) {
            System.out.println("Could not connect to database");

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println("Could not connect to database");
            }

        }

        return false;
    }

    public int addFollowerRelationship(int search_id, Long user1, Long user2) {
        Connection con = null;
        PreparedStatement pst = null;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "INSERT INTO followers (user_id, search_id, follower_id) "
                    + "SELECT " + user1 + ", " + search_id + ", " + user2
                    + "  WHERE NOT EXISTS (SELECT 1 FROM followers "
                    + "WHERE user_id = " + user1 + " AND search_id = "
                    + search_id + " AND follower_id=" + user2 + " );";

            pst = con.prepareStatement(stm);
            pst.executeUpdate();

            return 1;
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    public boolean isFollowers(long user_id, int search_id) {

        Connection con = null;
        PreparedStatement pst = null;
        try {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con
                    .prepareStatement("select followers from profiles where user_id = '"
                            + user_id + "'and search_id=" + search_id + ";");
            ResultSet rs = pst.executeQuery();
            rs.next();
            con.close();
            return rs.getBoolean(1);

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return false;
    }

    public int setFollowers(int search_id, long user_id, boolean enable) {
        Connection con = null;
        PreparedStatement pst = null;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            String stm = "UPDATE profiles SET followers = '" + enable
                    + "' WHERE user_id = '" + user_id + "' and search_id='"
                    + search_id + "';";

            pst = con.prepareStatement(stm);
            pst.executeUpdate();
            return 1;
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    public int getSearchID() {

        Connection con = null;
        PreparedStatement pst = null;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con.prepareStatement("SELECT MAX(search_id) FROM searchs;");
            ResultSet rs = pst.executeQuery();
            rs.next();
            con.close();

            return rs.getInt(1);

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    public int getFirstProfile_id(int search_id) {

        Connection con = null;
        PreparedStatement pst = null;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con
                    .prepareStatement("SELECT min(profile_id) FROM profiles where search_id='"
                            + search_id + "';");
            ResultSet rs = pst.executeQuery();
            rs.next();
            con.close();

            return rs.getInt(1);

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    public int getNextProfile_id(int profile_id, int search_id) {

        Connection con = null;
        PreparedStatement pst = null;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con
                    .prepareStatement("SELECT profile_id FROM profiles WHERE search_id='"
                            + search_id
                            + "' and profile_id > "
                            + profile_id
                            + "  LIMIT 1;");
            ResultSet rs = pst.executeQuery();
            rs.next();
            con.close();

            return rs.getInt(1);

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    public int getLastProfile_id(int search_id) {

        Connection con = null;
        PreparedStatement pst = null;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con
                    .prepareStatement("SELECT MAX(profile_id) FROM profiles WHERE search_id='"
                            + search_id + "';");
            ResultSet rs = pst.executeQuery();
            rs.next();
            con.close();

            return rs.getInt(1);

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return -1;
    }

    public User getUserOnDatabase(long user_id, int search_id) {
        User user = null;
        Connection con = null;
        PreparedStatement pst = null;

        try {
            con = DriverManager.getConnection(url, userdb, password);

            pst = con
                    .prepareStatement("select valid,protected,overflow from profiles where user_id="
                            + user_id + " and search_id='" + search_id + "';");

            ResultSet rs = pst.executeQuery();
            boolean test = rs.next();
            con.close();
            if (test == false)
                return null;
            user = new User(Long.toString(user_id));

            boolean valid = rs.getBoolean(1);
            user.setValid(valid);

            boolean restrict = rs.getBoolean(2);
            user.setRestrict(restrict);

            boolean overflow = rs.getBoolean(3);
            user.setOverflow(overflow);

            return user;

        } catch (SQLException ex) {
            System.out.println(ex.getMessage());

        } finally {

            try {
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

        }

        return null;
    }

}
