import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/** Entry point for follower list. */
public class App {

    public static void main(String[] args)
    {
        DataBase dataBase = new DataBase();
        ThreadManager threadManager= new ThreadManager();
        int search_id ;

        User user;
        Boolean followers;

        ArrayList<Long> idList= new ArrayList<Long>();

            File file = new File("id.list");
            FileReader fileReader;
            try {
                fileReader = new FileReader(file);
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            String line;

                while ((line = bufferedReader.readLine()) != null) {
                    idList.add(Long.parseLong(line));
                }

                fileReader.close();
            } catch (IOException e) {

                e.printStackTrace();
            } catch (NumberFormatException e) {

                e.printStackTrace();
            }

            search_id = dataBase.getSearchID();
            int i =0;
            int size = idList.size();
            for(Long temp :idList)
            {
                i++;
                user =dataBase.getUserOnDatabase(temp,search_id);
                if(user==null)
                    break;
                System.out.println("List: user "+i+"/"+size+" RelationShip: User_id: "+temp);
                    followers = dataBase.isFollowers(temp, search_id);

                    if(followers == null)
                    followers=false;

                    if(!followers )
                    {

                        ArrayList<Long> userFollowers = user.getFollowers();
                        System.out.println(user.getResponseCode());
                        if( user.getResponseCode() == 200 && userFollowers != null)
                        {
                            threadManager.setListSize(size);
                            threadManager.setSearch_id(search_id);

                            userFollowers.add(0,(long) i);
                            userFollowers.add(1,Long.parseLong(user.getUser_id()));
                            threadManager.addUser(userFollowers);

                        }

                    }

            }
            System.out.println("List complete");

        }

    }
