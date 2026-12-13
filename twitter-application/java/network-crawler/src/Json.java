import java.io.BufferedReader;
import java.io.IOException;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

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
        BufferedReader reader;
        JSONParser parser = new JSONParser();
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
