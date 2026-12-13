import java.util.ArrayList;

import org.json.simple.JSONObject;

/** Represent user data for this stage of collection. */
public class User {

    private String user_id;
    boolean valid;
    private boolean restrict;
    private boolean overflow;
    private boolean follower;
    private ArrayList<Long> followers;
    private int responseCode;

    public int getResponseCode() {
        return responseCode;
    }

    private String followersPage(String next_cursor) {
        return "https://api.twitter.com/1.1/followers/ids.json?cursor="
                + next_cursor + "&user_id=" + user_id.toString()+"&count=5000";
    }

    public ArrayList<Long> getFollowers() {
        makeFollowersList();
        return followers;
    }

    private Json getJson(String url) {
        Json json = new Json(url);
        return json;
    }

    private void makeFollowersList()
    {
        String pageFollowers =  followersPage("-1");
        long next_cursor;
        followers= new ArrayList<Long>();
        int i =0;
        do
        {
            next_cursor=0;
            Json json =getJson(pageFollowers);
            JSONObject jsonObject = json.readJsonFromUrl();
            this.responseCode=json.getResponseCode();

            if(json.getSuccess())
            {
                next_cursor = (Long) jsonObject.get("next_cursor");
                @SuppressWarnings("unchecked")
                ArrayList<Long> ids = (ArrayList<Long>) jsonObject.get("ids");
                followers.addAll(ids);
                pageFollowers =  followersPage(Long.toString(next_cursor));

                System.out.println("Page: "+i++);
            }
            else
                this.setRestrict(true);

        }while(next_cursor!=0);

    }

    public void showFollowers() {

    int i = 1;
        for (long e : followers ) {

            System.out.print(e+" ");
            i++;
            if(i%10==0)
                System.out.println();
        }
        System.out.println();
    }

    public void sleepOneTime(int time) {
        try {
            Thread.sleep(1000 * 60 * time);

        } catch (InterruptedException ex) {
        }

    }

    public  User(String user_id)
    {
        this.user_id = user_id;

    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public boolean isRestrict() {
        return restrict;
    }

    public void setRestrict(boolean restrict) {
        this.restrict = restrict;
    }

    public boolean isOverflow() {
        return overflow;
    }

    public void setOverflow(boolean overflow) {
        this.overflow = overflow;
    }

    public void setFollowers(boolean followers) {
        this.follower = followers;

    }

    public boolean isFollowers() {
        return follower;
    }

}
