import java.util.ArrayList;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class User {

    private static boolean debug;
    private final static int max_overflow = 200;
    private ArrayList<Long> followers;
    private ArrayList<Long> friends;
    private boolean overflow;
    private ArrayList profile;
    private float ratio;
    private int responseCode;

    private Boolean restrict;
    int time = 60;
    private String user_id;

    private boolean valid;

    public  User(String user_id)
    {
        this.user_id = user_id;

        this.makeProfile();
        if(this.isValid() && !this.overflow)
        {
            this.makeFriendsList();
            this.makeFollowersList();
        }
    }

    private String followersPage(String next_cursor) {
        return "http://api.twitter.com/1/followers/ids.json?cursor="
                + next_cursor + "&user_id=" + user_id.toString();
    }

    private String friendsPage(String next_cursor) {
        return "http://api.twitter.com/1/friends/ids.json?cursor="
                + next_cursor + "&user_id=" + user_id.toString();
    }

    public ArrayList<Long> getFollowers() {
        return followers;
    }

    public ArrayList<Long> getFriends() {
        return friends;
    }

    private Json getJson(String url) {
        Json json = new Json(url);
        return json;
    }

    public ArrayList getProfile() {
        return profile;
    }

    public int getResponseCode() {
        return responseCode;
    }

    public String getUser_id() {
        return user_id;
    }
    public Boolean isRestrict() {
        return restrict;
    }
    public Boolean isValid() {
        return valid;
    }

    private ArrayList<Long> makeFollowersList()
    {
        String pageFollwers =  followersPage("-1");
        long next_cursor;
        followers= new ArrayList<Long>();
        int i =0;
        do
        {
            next_cursor=0;
            Json json =getJson(pageFollwers);
            JSONObject jsonObject = json.readJsonFromUrl();
            this.responseCode=json.getResponseCode();

            if(json.getSuccess())
            {
                next_cursor = (Long) jsonObject.get("next_cursor");
                ArrayList<Long> ids = (ArrayList<Long>) jsonObject.get("ids");
                followers.addAll(ids);
                pageFollwers =  followersPage(Long.toString(next_cursor));
                if(debug)
                System.out.println("Page: "+i++);
            }
            else
                this.setRestrict(true);

        }while(next_cursor!=0);
        return followers;

    }

    private ArrayList<Long> makeFriendsList()
    {
        String pageFriends =  friendsPage("-1");
        long next_cursor;
        friends= new ArrayList<Long>();
        int i =0;
        do
        {
            next_cursor=0;
            Json json =getJson(pageFriends);
            JSONObject jsonObject = json.readJsonFromUrl();
            this.responseCode=json.getResponseCode();

            if(json.getSuccess())
            {
                next_cursor = (Long) jsonObject.get("next_cursor");
                ArrayList<Long> ids = (ArrayList<Long>) jsonObject.get("ids");
                friends.addAll(ids);
                pageFriends =  friendsPage(Long.toString(next_cursor));
                if(debug)
                System.out.println("Page: "+i++);
            }
            else
                this.setRestrict(true);

        }while(next_cursor!=0);
        return friends;

    }

    private ArrayList makeProfile()
    {
        int time = this.time;
        String pageProfile =  profilePage();
        profile= new ArrayList();
        int i =0;
            Json json =getJson(pageProfile);
            JSONObject jsonObject = json.readJsonFromUrl();
            this.responseCode=json.getResponseCode();

            if(json.getSuccess())
            {

                this.setValid(true);
                this.restrict = (Boolean) jsonObject.get("protected");
                profile.add((Boolean)this.valid);
                profile.add((Long)jsonObject.get("id"));
                System.out.println("USER: " + profile.get(1).toString());

                profile.add((Long)jsonObject.get("search_id"));
                profile.add(jsonObject.get("name").toString());
                profile.add(jsonObject.get("screen_name").toString());
                profile.add(jsonObject.get("location").toString());
                profile.add(jsonObject.get("profile_image_url").toString());
                profile.add(jsonObject.get("description").toString());
                profile.add(this.restrict.toString());
                profile.add((Long)jsonObject.get("followers_count"));
                profile.add((Long)jsonObject.get("friends_count"));
                profile.add(jsonObject.get("created_at").toString());
                profile.add((Long)jsonObject.get("favourites_count"));
                profile.add((Long)jsonObject.get("utc_offset"));
                profile.add((String)jsonObject.get("time_zone"));
                profile.add((Boolean)jsonObject.get("geo_enabled"));
                profile.add((Boolean)jsonObject.get("verified"));
                profile.add((Long)jsonObject.get("statuses_count"));
                profile.add((String)jsonObject.get("lang"));
                profile.add((Boolean)jsonObject.get("contributors_enabled"));
                profile.add((Boolean)jsonObject.get("is_translator"));
                profile.add((Long)jsonObject.get("listed_count"));
                profile.add((String)jsonObject.get("url"));

                boolean test_contribution =Boolean.parseBoolean(profile.get(19).toString());

                if(!this.restrict &&( test_contribution == true) && (Integer.parseInt(profile.get(17).toString()) > 0))
                {
                    JSONParser parser = new JSONParser();
                    JSONObject jsonStatus = null;
                    try {
                        jsonStatus = (JSONObject) parser.parse(jsonObject.get("status").toString());

                    } catch (ParseException e) {

                        e.printStackTrace();
                    }

                    profile.add((String)jsonStatus.get("created_at"));
                    profile.add((String)jsonStatus.get("text"));
                    profile.add((Long)jsonStatus.get("retweet_count"));
                }
                else
                {
                    profile.add("Sat Dec 14 00:00:00 +0000 1901");
                    profile.add("");
                    profile.add(0);
                }

                Long a = Long.parseLong(profile.get(9).toString());
                Long b = Long.parseLong(profile.get(10).toString());
                if(b != 0)
                    this.ratio =  (float)a / (float)b;
                else
                    this.ratio = 0;

                profile.add(ratio);

                if (a > User.max_overflow || b > User.max_overflow)
                    this.overflow = true;

                profile.add(this.overflow);
            }
            else
            {
                this.setValid(false);
                profile.add(this.valid);
                System.out.println("User: "+profile.get(0)+" invalid response code:" + getResponseCode());
            }

        return profile;

    }

    private String profilePage() {
        return "http://api.twitter.com/1/users/show.json?user_id="
                + user_id.toString();
    }

    private void setRestrict(Boolean restrict) {
        this.restrict = restrict;
    }

    private void setValid(Boolean valid) {
        this.valid = valid;
    }

    public void ShowFollowers() {

        int i=0;
        for (long e : followers ) {

            System.out.print(e+" ");
            i++;
            if(i%10==0)
                System.out.println();
        }
        System.out.println();
    }

    public void ShowFriends() {

    int i = 1;
        for (long e : friends ) {

            System.out.print(e+" ");
            i++;
            if(i%10==0)
                System.out.println();
        }
        System.out.println();
    }
    public void showProfile() {

        for (Object e : profile ) {

            System.out.println(e);
        }
        System.out.println();
    }

    public void sleepOneTime(int time) {
        try {
            Thread.sleep(1000 * 60 * time);

        } catch (InterruptedException ex) {
        }

    }

    @Override
    public String toString()
    {
        return "id=" + this.user_id + " name=" + this.profile.get(3) + " restrict=" + this.profile.get(8) + " valid=" + this.isValid() + " overflow=" + this.overflow+ " "+profile.toString();
    }

}
