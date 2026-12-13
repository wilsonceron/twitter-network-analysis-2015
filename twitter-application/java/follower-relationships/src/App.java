import java.util.ArrayList;

/** Entry point for follower relationships. */
public class App {

    public static void main(String[] args)
    {
        DataBase dataBase = new DataBase();
        ThreadManager threadManager= new ThreadManager();
        int search_id ;

        User user;
        int i;
        while(true)
        {
            search_id = dataBase.getSearchID();
            int max =dataBase.getLastUser_id(search_id);
            for(i=max;i>0 ;i--)
            {

                user =dataBase.getUserOnDatabase(i,search_id);
                if(user==null)
                    break;

                System.out.println("RelationShip: t_id: "+i+" User_id: "+user.getUser_id());
                if(user.isValid() && !user.isRestrict() && !user.isOverflow() && !user.isFollowers())
                {
                        ArrayList<Long> userFollowers = user.getFollowers();

                        if( user.getResponseCode() ==200 &&  userFollowers != null)
                        {

                                threadManager.setListSize(max);
                                threadManager.setSearch_id(search_id);

                                userFollowers.add(0,(long) i);
                                userFollowers.add(1,Long.parseLong(user.getUser_id()));
                                threadManager.addUser(userFollowers);
                        }

                        if(i==0)
                            max=dataBase.getLastUser_id(search_id);

                }

            }

        }

    }

}
