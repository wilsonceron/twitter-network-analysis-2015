import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/** Represent user data for this stage of collection. */
public class User {

    private static int max_overflow=5000;
    private String user_id;
    boolean valid;
    private String name;
    private String screen_name;
    private String location;
    private String url;
    private String description;
    private boolean restrict;
    private long followers_count;
    private long friends_count;
    private long listed_count;
    private String created_at;
    private long favourites_count;
    private long utc_offset;
    private String time_zone;
    private boolean geo_enabled;
    private boolean verified;
    private long statuses_count;
    private String lang;
    private boolean contributors_enabled;
    private boolean is_translator;
    private String profile_image_url;
    private String status_created_at;
    private String status_text;
    private long status_retweet_count;
    private float ratio;
    private boolean overflow;
    private int responseCode;

    public int getResponseCode() {
        return responseCode;
    }
    private String profilePage() {
        return "https://api.twitter.com/1.1/users/show.json?user_id="
                + user_id.toString();
    }

    private Json getJson(String url) {
        Json json = new Json(url);
        return json;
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
        makeProfile();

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getScreen_name() {
        return screen_name;
    }

    public void setScreen_name(String screen_name) {
        this.screen_name = screen_name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isRestrict() {
        return restrict;
    }

    public void setRestrict(boolean restrict) {
        this.restrict = restrict;
    }

    public long getFollowers_count() {
        return followers_count;
    }

    public void setFollowers_count(long followers_count) {
        this.followers_count = followers_count;
    }

    public long getFriends_count() {
        return friends_count;
    }

    public void setFriends_count(long friends_count) {
        this.friends_count = friends_count;
    }

    public long getListed_count() {
        return listed_count;
    }

    public void setListed_count(long listed_count) {
        this.listed_count = listed_count;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public long getFavourites_count() {
        return favourites_count;
    }

    public void setFavourites_count(long favourites_count) {
        this.favourites_count = favourites_count;
    }

    public long getUtc_offset() {
        return utc_offset;
    }

    public void setUtc_offset(long utc_offset) {
        this.utc_offset = utc_offset;
    }

    public String getTime_zone() {
        return time_zone;
    }

    public void setTime_zone(String time_zone) {
        this.time_zone = time_zone;
    }

    public boolean isGeo_enabled() {
        return geo_enabled;
    }

    public void setGeo_enabled(boolean geo_enabled) {
        this.geo_enabled = geo_enabled;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public long getStatuses_count() {
        return statuses_count;
    }

    public void setStatuses_count(long statuses_count) {
        this.statuses_count = statuses_count;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public boolean isContributors_enabled() {
        return contributors_enabled;
    }

    public void setContributors_enabled(boolean contributors_enabled) {
        this.contributors_enabled = contributors_enabled;
    }

    public boolean isIs_translator() {
        return is_translator;
    }

    public void setIs_translator(boolean is_translator) {
        this.is_translator = is_translator;
    }

    public String getProfile_image_url() {
        return profile_image_url;
    }

    public void setProfile_image_url(String profile_image_url) {
        this.profile_image_url = profile_image_url;
    }

    public String getStatus_created_at() {
        return status_created_at;
    }

    public void setStatus_created_at(String status_created_at) {
        this.status_created_at = status_created_at;
    }

    public String getStatus_text() {
        return status_text;
    }

    public void setStatus_text(String status_text) {
        this.status_text = status_text;
    }

    public long getStatus_retweet_count() {
        return status_retweet_count;
    }

    public void setStatus_retweet_count(long status_retweet_count) {
        this.status_retweet_count = status_retweet_count;
    }

    public float getRatio() {
        return ratio;
    }

    public void setRatio(float ratio) {
        this.ratio = ratio;
    }

    public boolean isOverflow() {
        return overflow;
    }

    public void setOverflow(boolean overflow) {
        this.overflow = overflow;
    }

    public String toString()
    {
        return ""+valid+" "+name+" "+screen_name+" "+location+" "+url+" "+description+" "+restrict+" "+user_id+" "+" "+followers_count+" "+friends_count+" "+listed_count+" "+created_at+" "+favourites_count+" "+utc_offset+" "+time_zone +" "+geo_enabled +" "+verified +" "+statuses_count +" "+lang +" "+contributors_enabled +" "+is_translator +" "+profile_image_url +" "+status_created_at +" "+status_text +" "+status_retweet_count +" "+ratio +" "+overflow;

    }

    public String showProfile()
    {
        return "Valid: "+valid+"\n Name: "+name+"\n Screen_name: "+screen_name+"\n Place: "+location+"\n Url: "+url+"\n Description: "+description+"\n Restrict: "+restrict+"\n User_id: "+user_id+" "+"\nFollowers_count: "+followers_count+"\n Friends_count: "+friends_count+"\n Listed_count: "+listed_count+"\n Created_at: "+created_at+"\nFavourites_count: "+favourites_count+"\n Utc_offset: "+utc_offset+"\n Time_zone: "+time_zone +"\n Geo_enabled: "+geo_enabled +"\n Verified: "+verified +"\n Statuses_count: "+statuses_count +"\n Lang: "+lang +"\n Contributors_enabled: "+contributors_enabled +"\n Is_translator "+is_translator +"\n Profile_image_url:  "+profile_image_url +"\n Status_created_at: "+status_created_at +"\n status_text: "+status_text +"\n Status_retweet_count: "+status_retweet_count +"\n Ratio: "+ratio +"\n Overflow: "+overflow;

    }

    public void makeProfile()
    {
        String pageProfile =  profilePage();
            Json json =getJson(pageProfile);
            JSONObject jsonProfile = json.readJsonFromUrl();
            this.responseCode=json.getResponseCode();

            if(json.getSuccess())
            {
                this.setValid(true);
                this.setName(jsonProfile.get("name") == null ? "": jsonProfile.get("name").toString());
                this.setScreen_name(jsonProfile.get("screen_name") == null ? "": jsonProfile.get("screen_name").toString());

                this.setLocation(jsonProfile.get("location") == null ? "" : jsonProfile.get("location").toString());
                this.setUrl( jsonProfile.get("url") == null ? "" : jsonProfile.get("url").toString());
                this.setDescription(jsonProfile.get("description") == null ? "" : jsonProfile.get("description").toString());
                this.setRestrict(Boolean.parseBoolean(jsonProfile.get("protected").toString()));
                this.setFollowers_count( Long.parseLong(jsonProfile.get("followers_count").toString()));
                this.setFriends_count(Long.parseLong(jsonProfile.get("friends_count").toString()));
                this.setListed_count(Long.parseLong(jsonProfile.get("listed_count").toString()));
                this.setCreated_at(jsonProfile.get("created_at").toString());
                this.setFavourites_count(Long.parseLong(jsonProfile.get("favourites_count").toString()));
                this.setUtc_offset(jsonProfile.get("utc_offset") == null ? 0 : Long.parseLong(jsonProfile.get("utc_offset").toString()));
                this.setTime_zone(jsonProfile.get("time_zone")== null ? "" : jsonProfile.get("time_zone").toString());
                this.setGeo_enabled(Boolean.parseBoolean(jsonProfile.get("geo_enabled").toString()));
                this.setVerified(Boolean.parseBoolean(jsonProfile.get("verified").toString()));
                this.setStatuses_count(Long.parseLong(jsonProfile.get("statuses_count").toString()));
                this.setLang( jsonProfile.get("lang")== null ? "" :jsonProfile.get("lang").toString());
                this.setContributors_enabled(Boolean.parseBoolean(jsonProfile.get("contributors_enabled").toString()));
                this.setIs_translator(Boolean.parseBoolean(jsonProfile.get("is_translator").toString()));
                this.setProfile_image_url(jsonProfile.get("profile_image_url")==null ? "" :jsonProfile.get("profile_image_url").toString());

                boolean restrict = Boolean.parseBoolean(jsonProfile.get("protected").toString());
                boolean test_contribution = Boolean.parseBoolean(jsonProfile.get("contributors_enabled").toString());

                if (restrict && (test_contribution == true) && (this.getStatuses_count()> 0)) {
                    JSONParser parser = new JSONParser();
                    JSONObject jsonStatus = null;

                    try {
                        jsonStatus = (JSONObject) parser.parse(jsonProfile.get("status").toString());
                    } catch (ParseException e) {

                        e.printStackTrace();
                    }

                    this.setStatus_created_at(jsonStatus.get("created_at").toString());

                    this.setStatus_text(jsonStatus.get("text").toString());

                    this.setStatus_retweet_count(Long.parseLong(jsonStatus.get("retweet_count").toString()));

                } else {

                    System.out.println();

                    this.setStatus_created_at("");

                    this.setStatus_text("");

                    this.setStatus_retweet_count(0);
                }
                long a = this.getFollowers_count();
                long b = this.getFriends_count();
                float ratio;
                if(b != 0)
                    ratio =  (float)a / (float)b;
                else
                    ratio = 0;

                this.setRatio(ratio);

                if (a > max_overflow || b > max_overflow)
                    this.setOverflow(true);
            }

    }

}
