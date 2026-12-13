import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;

import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.params.ConnRoutePNames;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.CoreConnectionPNames;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import proxy.MyProxy;
import proxy.ProxyManager;

public class ConnectionManager {

    private static ConnectionManager myInstance = null;
    private int responseCode;

    private ConnectionManager()
    {

    }

    public synchronized static ConnectionManager getInstance()
    {
        if (myInstance == null )
        {
                myInstance = new ConnectionManager();
            }
            return myInstance;
    }
    public int getResponseCode() {
        return responseCode;
    }

    public JSONObject getUrlConnection(String url)
    {
        JSONObject jsonObject = null;

        do
        {
                jsonObject=httpClientRequest(url,false);
                if(responseCode==200)
                    return jsonObject;

                if(responseCode==404)
                    return jsonObject;

                if(responseCode==401)
                    return jsonObject;

                if(responseCode==400)
                {
                    System.out.println("Rate limit or connection failure. Waiting ten seconds.");
                     sleepOneTime(1);
                }

        }while(responseCode==400);

        return jsonObject;
    }

        private JSONObject httpClientRequest(String url, boolean useProxy)
        {

            BufferedReader reader=null;
            JSONObject jsonObject = null;
            JSONParser parser = null;
            HttpURLConnection urlConnection;
            int testProxyError=0;

            try {

                urlConnection = (HttpURLConnection) new URL(url).openConnection();

                responseCode=urlConnection.getResponseCode();

                if(responseCode==404 && testProxyError<3)
                {
                    testProxyError++;
                    responseCode=400;
                }

                if(responseCode==401 || responseCode==404)
                    return jsonObject;

                if(responseCode==200)
                {
                    InputStreamReader input = new InputStreamReader(urlConnection.getInputStream(),Charset.forName("UTF-8"));
                    reader = new BufferedReader(input);
                     parser = new JSONParser();
                    try {
                        jsonObject = (JSONObject) parser.parse(reader);
                        responseCode=200;
                        return jsonObject;
                    } catch (ParseException e) {
                        System.out.println("Unable to parse proxy response");
                        responseCode=-1;
                    }

                }

                if((responseCode!=200 && responseCode!=400) ||(responseCode==-1))
                {   if(useProxy)
                    {
                        System.out.println("Connection failed...");
                        responseCode=400;
                    }
                }

                System.out.println(responseCode);

            } catch (IOException e) {
                System.out.println("IOException responsecode: "+responseCode);

                responseCode=400;
            }
    return jsonObject;
    }

public void sleepOneTime(int time) {
        try {
            Thread.sleep(1000 * 60 * time/6);

        } catch (InterruptedException ex) {
        }

    }
}
