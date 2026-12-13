/** Represent a post and its related entities. */
public class Tweet {

    private String tweet_id;
    private String user_id;
    private String created_at;
    private String text;
    private String source;
    private boolean truncated;
    private String in_reply_to_status_id;
    private String in_reply_to_user_id;
    private String in_reply_to_screen_name;
    private boolean coordinates;
    private float latitude;
    private float longitude;
    private String user_mentions;
    private boolean mention;
    private boolean hashtag;
    private String hashtags;
    private boolean favorited;
    private boolean retweeted;
    private boolean rt;
    private String rt_tweet_id;
    private String place_id;
    private String lang;

    public Tweet(String tweet_id)
    {
        this.tweet_id= tweet_id;
    }

    public float getLatitude() {
        return latitude;
    }

    public void setLatitude(float latitude) {
        this.latitude = latitude;
    }

    public float getLongitude() {
        return longitude;
    }

    public void setLongitude(float longitude) {
        this.longitude = longitude;
    }

    public String getRT_tweet_id() {
        return rt_tweet_id;
    }

    public boolean isCoordinates() {
        return coordinates;
    }

    public void setCoordinates(boolean coordinates) {
        this.coordinates = coordinates;
    }

    public void setRT_tweet_id(String rT_tweet_id) {
        rt_tweet_id = rT_tweet_id;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getRt_tweet_id() {
        return rt_tweet_id;
    }

    public void setRt_tweet_id(String rt_tweet_id) {
        this.rt_tweet_id = rt_tweet_id;
    }

    public boolean isMention() {
        return mention;
    }

    public void setMention(boolean mention) {
        this.mention = mention;
    }

    public String getUser_mentions() {
        return user_mentions;
    }

    public void setUser_mentions(String user_mentions) {
        this.user_mentions = user_mentions;
    }

    public boolean isHashtag() {
        return hashtag;
    }

    public void setHashtag(boolean hashtag) {
        this.hashtag = hashtag;
    }

    public String getTweet_id() {
        return tweet_id;
    }
    public void setTweet_id(String tweet_id) {
        this.tweet_id = tweet_id;
    }
    public String getCreated_at() {
        return created_at;
    }
    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }
    public String getText() {
        return text;
    }
    public void setText(String text) {
        this.text = text;
    }
    public String getSource() {
        return source;
    }
    public void setSource(String source) {
        this.source = source;
    }
    public boolean isTruncated() {
        return truncated;
    }
    public void setTruncated(boolean truncated) {
        this.truncated = truncated;
    }
    public String getIn_reply_to_status_id() {
        return in_reply_to_status_id;
    }
    public void setIn_reply_to_status_id(String in_reply_to_status_id) {
        this.in_reply_to_status_id = in_reply_to_status_id;
    }
    public String getIn_reply_to_user_id() {
        return in_reply_to_user_id;
    }
    public void setIn_reply_to_user_id(String in_reply_to_user_id) {
        this.in_reply_to_user_id = in_reply_to_user_id;
    }
    public String getIn_reply_to_screen_name() {
        return in_reply_to_screen_name;
    }
    public void setIn_reply_to_screen_name(String reply_to_screen_name) {
        this.in_reply_to_screen_name = reply_to_screen_name;
    }
    public String getHashtags() {
        return hashtags;
    }
    public void setHashtags(String hashtags) {
        this.hashtags = hashtags;
    }
    public boolean isFavorited() {
        return favorited;
    }
    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }

    public boolean isRetweeted() {
        return retweeted;
    }
    public void setRetweeted(boolean retweeted) {
        this.retweeted = retweeted;
    }

    public boolean isRt() {
        return rt;
    }

    public void setRt(boolean rT) {
        rt = rT;
    }

    public String getPlace_id() {
        return place_id;
    }

    public void setPlace_id(String place_id) {
        this.place_id = place_id;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String toString()
    {
        return  ""+tweet_id+" "+created_at+" "+ text+" "+ source+" "+truncated+" "+in_reply_to_status_id +" "+in_reply_to_user_id+" "+in_reply_to_screen_name+" "+coordinates+" "+hashtags+" "+favorited+" "+retweeted+" "+rt;
    }

    public String showTweet()
    {
        return "Tweet_id:"+tweet_id+"\nCreated_at: "+created_at+"\nText: "+text+"\n Source: "+source+"\nTruncated: "+truncated+"\nIn_reply_to_status_id: "+in_reply_to_status_id  +
                "\nIn_reply_to_user_id: "+in_reply_to_user_id +"\nReply_to_screen_name: "+in_reply_to_screen_name +"\nCoordinates: "+coordinates+"\n Mention: "+mention+"\nUser_Mentions: "+user_mentions +"\nHashtags: "+hashtags +"\nFavorited: "
                +favorited+"\nRetweeted: "+retweeted+"\nRT: "+rt+"\nRt_tweet_id: "+rt_tweet_id+"\nRT: "+rt+"\nPlace_id: "+place_id+"\nLang: "+lang;
    }

}
