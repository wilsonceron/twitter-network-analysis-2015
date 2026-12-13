import org.json.simple.JSONObject;

/** Parse the response from the historical API. */
public class Json {

    private String url;
    private int responseCode;
    private Boolean success;
    private ConnectionManager connectionManager;

    public Boolean getSuccess() {
        return success;
    }

    public int getResponseCode() {
        return responseCode;
    }

    public Json(String url) {
        this.url = url;

    }

    public JSONObject readJsonFromUrl() {
        JSONObject jsonObject = null;

        connectionManager=ConnectionManager.getInstance();

        jsonObject = connectionManager.getUrlConnection(url);
        this.responseCode=connectionManager.getResponseCode();
        if(responseCode==200)
        {
            this.success=true;
            return jsonObject;
        }
        this.success=false;
        return null;
    }

}
