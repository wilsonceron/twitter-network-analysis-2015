/** Entry point for friend profiles. */
public class App {

    public static void main(String[] args)
    {
        DataBase dataBase = new DataBase();
        int search_id ;
        int i;
        boolean debug=true;
        while(true)
        {
            search_id = dataBase.getSearchID();
            int max = dataBase.getLastFriend_id(search_id);
            for(i=1; i<= max;i++)
            {

                Long friend_id = dataBase.getFriend(i, search_id);
                if(friend_id==null)
                {
                    if(debug)
                    System.out.println("GetFriends fr_id: "+i+": no user to search_id "+search_id);
                    break;
                }

                if(!dataBase.isUserOnDatabase(search_id, friend_id.toString()))
                {
                    User f = new User(friend_id.toString());

                        if(f.getResponseCode()==200)
                        {
                            if(debug)
                                System.out.println("fr_id: "+i+" Saving friend profile of user: "+friend_id+"...");
                            dataBase.saveProfile(search_id, f);
                        }
                        else
                            System.out.println("User not valid or restrict! Going to the next user...");
                }
                else
                    {
                        if(debug)
                        System.out.println("fr_id: "+i+" Friend profile of User: "+friend_id+" already exists on database....");
                    }

                    if(i==max)
                        max=dataBase.getLastFriend_id(search_id);

                    if(i==max)
                        break;
            }
        }

    }

}
