import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class App {

    public static void main(String[] args) {

        ArrayList<Long> userList = new ArrayList<Long>();

        if(args.length == 2)
        {
            String par = args[0];
            if(par.equalsIgnoreCase("-id"))
            {
                userList.add(Long.parseLong(args[1]));
            }
            else if(par.equalsIgnoreCase("-l"))
            {
                BufferedReader br = null;

                 try {
                     br = new BufferedReader(new FileReader(args[1]));
                    String line = br.readLine();

                    while (line != null) {
                        userList.add(Long.parseLong(line));
                        System.out.println("Record read");
                        line = br.readLine();
                    }

                    br.close();
                } catch (FileNotFoundException e) {

                    e.printStackTrace();
                } catch (IOException e) {

                    e.printStackTrace();
                } finally {

                }

            }
        }
        else
        {
            throw new IllegalArgumentException("Provide a seed or list");
        }

        DataBase dataBase = new DataBase();
        int search_id = dataBase.generateNewSearch();

         ArrayList<Long> userFriends;
         ArrayList<Long> userFollowers;

        System.out.println("Starting collection at seed: "+userList.get(0));

        while (!userList.isEmpty())
        {
            Long id = userList.get(0);
            User user = dataBase.getUser(id.toString());

            if(!dataBase.isOnDatabase(search_id, id))
            {
                System.out.println("Saving profile for user: "+id);
                dataBase.saveProfile(search_id);
            }

            userFriends=user.getFriends();

            if(userFriends != null)
            {   System.out.println("Saving friend profiles for user: "+id);

                for (Long friend_id : userFriends)
                {
                    User friend = dataBase.getUser(friend_id.toString());
                    if(!dataBase.isOnDatabase(search_id, friend_id))
                        dataBase.saveProfile(search_id);
                }
            }

            userFollowers=user.getFollowers();
            if(userFollowers != null)
            {
                System.out.println("Saving follower profiles for user: "+id);
                for (Long follower_id : userFollowers)
                {
                    User followers = dataBase.getUser(follower_id.toString());
                    if(!dataBase.isOnDatabase(search_id, follower_id))
                        dataBase.saveProfile(search_id);
                }
            }

            if(userFriends != null)
            {
                System.out.println("Storing relationships for user: "+id+" with friends");
                for (Long friend_id : userFriends)
                {
                    dataBase.addFriendRelationship(search_id, id, friend_id);
                    userList.add(friend_id);

                }
            }

            if(userFollowers != null)
            {
                System.out.println("Storing relationships for user: "+id+" with followers");
                for (Long follower_id : userFollowers)
                {
                    dataBase.addFollowerRelationship(search_id, id, follower_id);
                    userList.add(follower_id);
                }
            }

            System.out.println("Processed user: "+id+". Saving");

            userList.remove(0);

            FileWriter writer;
            try {
                writer = new FileWriter("output.txt");
                for(Long line: userList)
                {
                  writer.write(line.toString() + "\n");
                }

                writer.close();

            } catch (IOException e) {

                e.printStackTrace();
            }

        }

        System.out.println("Finished");
        System.exit(0);
    }

}
