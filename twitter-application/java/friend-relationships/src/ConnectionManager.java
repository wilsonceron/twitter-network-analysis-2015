import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import oauth.signpost.OAuthConsumer;
import oauth.signpost.commonshttp.CommonsHttpOAuthConsumer;
import oauth.signpost.exception.OAuthCommunicationException;
import oauth.signpost.exception.OAuthExpectationFailedException;
import oauth.signpost.exception.OAuthMessageSignerException;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.DefaultHttpClient;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/** Manage signed requests to the historical Twitter API. */
public class ConnectionManager {

    private static ConnectionManager myInstance = null;
    private int responseCode;
    private int tokensNumber;
    private int currentToken;
    private String []consumerKey;
    private String []consumerSecret;
    private String []accessToken;
    private String []accessSecret;
    private int time=1;

    private ConnectionManager()
    {
        readConfig();
    }

    /** Read settings from the process environment without logging values. */
    private void readConfig() {
        tokensNumber = 1;
        consumerKey = new String[] { java.util.Objects.requireNonNull(System.getenv("CONSUMER_KEY"), "Missing CONSUMER_KEY") };
        consumerSecret = new String[] { java.util.Objects.requireNonNull(System.getenv("CONSUMER_SECRET"), "Missing CONSUMER_SECRET") };
        accessToken = new String[] { java.util.Objects.requireNonNull(System.getenv("ACCESS_TOKEN"), "Missing ACCESS_TOKEN") };
        accessSecret = new String[] { java.util.Objects.requireNonNull(System.getenv("ACCESS_SECRET"), "Missing ACCESS_SECRET") };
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
        int wait=1;
        boolean error = false;
        JSONObject jsonObject = null;

        do
        {
                jsonObject=httpClientRequest(url);

                if(responseCode==200)
                    return jsonObject;

                if(responseCode==429)
                {
                    System.out.println("Response Code: "+responseCode);
                    System.out.println("Rate limit reached");
                    System.out.println("I'm waiting "+wait+" minutes...");
                    changeTokens();

                    sleepOneTime();
                     wait++;
                }
                else if(responseCode==400)
                {
                    System.out.println("Response Code: "+responseCode);
                    System.out.println("no connection");
                    System.out.println("I'm waiting "+wait+" minutes...");
                    sleepOneTime();
                     wait++;
                }
                else
                {
                    error=true;

                }

        }while((responseCode!=200) && (error!=true) );

        return jsonObject;
    }

        private void changeTokens()
        {
            currentToken= (currentToken+1)%tokensNumber;

        }

        private JSONObject httpClientRequest(String url)
        {
            BufferedReader reader=null;
            JSONObject jsonObject = null;
            JSONParser parser = null;
            OAuthConsumer consumer = new CommonsHttpOAuthConsumer(
            consumerKey[currentToken], consumerSecret[currentToken]);
            consumer.setTokenWithSecret(accessToken[currentToken], accessSecret[currentToken]);
            HttpGet request = new HttpGet(url);

            try {

                consumer.sign(request);

                DefaultHttpClient client = new DefaultHttpClient();
                HttpResponse response = client.execute(request);
                reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
                String line = reader.readLine();
                responseCode =response.getStatusLine().getStatusCode();
                if(responseCode!=200 && responseCode!=400 && responseCode!=429)
                System.out.println(line+" ResponseCode: "+responseCode);

                if(responseCode != 200)
                    return jsonObject;

                    if (line != null)
                    {
                        if (line.length() > 0)
                        {
                            parser = new JSONParser();

                                jsonObject = (JSONObject) parser.parse(line);

                                return jsonObject;
                        }
                    }

            } catch (IOException e) {
                System.out.println("IOException responsecode: "+responseCode);

                responseCode=400;
            } catch (ParseException e) {
                System.out.println("IOException responsecode: "+responseCode);
                responseCode=400;

            } catch (OAuthMessageSignerException e) {
                System.out.println("IOException responsecode: "+responseCode);
                responseCode=400;
            } catch (OAuthExpectationFailedException e) {
                System.out.println("IOException responsecode: "+responseCode);
                responseCode=400;
            } catch (OAuthCommunicationException e) {
                System.out.println("IOException responsecode: "+responseCode);
                responseCode=400;
            }
    return jsonObject;
    }

        void sleepOneTime() {
        try {
            Thread.sleep(1000 * 60 * time);

        } catch (InterruptedException ex) {
        }

    }
}
