/** Entry point for follower profiles. */
public class App {

    public static void main(String[] args)
    {
        DataBase dataBase = new DataBase();
        boolean debug=true;
        int search_id ;
        int i;
        while(true)
        {
            search_id = dataBase.getSearchID();
            int max =dataBase.getLastFollowerId(search_id);
            for(i=1;i<=max ;i++)
            {

                Long follower_id = dataBase.getFollower(i, search_id);
                if(follower_id==null)
                {
                    if(debug)
                    System.out.println("GetFollowers: no user fo_id "+i+" to search_id "+search_id);
                    break;
                }

                if(!dataBase.isUserOnDatabase(search_id, follower_id.toString()))
                {
                    User f = new User(follower_id.toString());
                    if(f.getResponseCode()==200)
                    {
                        if(debug)
                            System.out.println("fo_id: "+i+" Saving follower profile of user: "+follower_id+"...");
                        dataBase.saveProfile(search_id, f);

                    }
                    else
                        System.out.println("User not valid or restrict! Going to the next user...");
                }
                else
                    {
                    if(debug)
                        System.out.println("fo_id: "+i+" Follower profile of User: "+follower_id+" already exists on database....");
                    }

                if(i==max)
                    max=dataBase.getLastFollowerId(search_id);

                if(i==max)
                    break;
            }
        }

    }

}
