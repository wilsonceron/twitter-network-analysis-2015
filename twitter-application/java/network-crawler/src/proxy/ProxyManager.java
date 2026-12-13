package proxy;

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.params.ConnRoutePNames;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.CoreConnectionPNames;

public class ProxyManager {

    private ArrayList<MyProxy> proxyList;
    private File proxyFile;
    private static boolean debug=true;
    private static int index=0;
    private String proxiesListPath;
    private static ProxyManager myInstance = null;
    private static boolean update=false;
    private static int timeOut=1500;

      private ProxyManager(String proxiesListPath)
    {
        this.proxiesListPath=proxiesListPath;
        createAndUpdateProxyList(update);
    }
    public synchronized static ProxyManager getInstance(String ProxiesListPath) {
        if (myInstance == null) {
            myInstance = new ProxyManager(ProxiesListPath);
        }
        return myInstance;
    }
    public static int getIndex() {
        return index;
    }
    public  int getProxyListSize() {
        return proxyList.size();
    }

    public MyProxy getProxy() {
        if(index>=proxyList.size())
            index=0;
        MyProxy p = proxyList.get(index);
        index++;

        return p;
    }

    public void createAndUpdateProxyList(boolean update)
    {
        proxyFile = new File(this.proxiesListPath);
        createProxyList();

        System.out.println("Building proxy list...");
        if(update)
        {
            for (int i =0; i <proxyList.size();i++)
            {
                MyProxy p =proxyList.get(i);

                System.out.println("Testing proxy: "+(i+1)+"/"+proxyList.size());

                if(!testProxy(p))
                    proxyList.remove(i);
                if(proxyList.isEmpty())
                    createProxyList();
            }
            System.out.println(proxyList.size()+" available proxies");
        }
}
    private boolean testProxy(MyProxy p) {
        boolean result;

            result = testProxyUnAuthentication(p);

        return result;

    }

    private static boolean testProxyUnAuthentication(MyProxy p) {
        try
        {
            if(debug)
            {
                System.out.println("No authentication");
                System.out
                    .println("----------------------------------------------------");
            }
            HttpClient client = new DefaultHttpClient();
            HttpGet get = new HttpGet("https://api.twitter.com/");
            HttpHost proxy = new HttpHost(p.getHost(), p.getPort());
            client.getParams().setParameter(ConnRoutePNames.DEFAULT_PROXY,
                    proxy);

            client.getParams().setParameter(CoreConnectionPNames.SO_TIMEOUT,timeOut);
            HttpResponse response = client.execute(get);
            System.out.println("");
            HttpEntity enti = response.getEntity();
            if (response != null)
            {
                if(debug)
                {
                    System.out.println(response.getStatusLine());
                    System.out.println(response.toString());
                    System.out.println(p.getHost() + ":" + p.getPort()
                        + " @@ working");
                    System.out
                        .println("----------------------------------------------------");
                    System.out.println(p.getHost()+" "+p.getPort()+" ok");
                }
                return true;
            }
        } catch (Exception ex) {
            if(debug)
            {
                System.out
                    .println(p.getHost() + ":" + p.getPort() + "Proxy failed");
                System.out
                    .println("----------------------------------------------------");
            }
            if(debug)
                System.out.println(p.getHost()+" "+p.getPort()+" fail");
            return false;
        }
        if(debug)
            System.out.println(p.getHost()+" "+p.getPort()+" fail");
        return false;
    }

    private void createProxyList() {

        MyProxy proxyTemp = null;
        int lineCount = getLineCount();
        proxyList = new ArrayList<MyProxy>();
        Scanner scanner;
        try {
            scanner = new Scanner(proxyFile);

            for (int i = 0; i < lineCount; i++)
            {
                String line = scanner.nextLine();
                String[] fields = line.trim().split(":");

                if (fields.length == 2) {
                    proxyTemp = new MyProxy(fields[0],
                            Integer.parseInt(fields[1]));

                }
                if (fields.length == 4) {
                    proxyTemp = new MyProxy(fields[0],
                            Integer.parseInt(fields[1]), fields[2],
                            fields[3]);
                }
                proxyList.add(proxyTemp);

            }
            scanner.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getLineCount() {
        int result = 0;

        try {
            Scanner scanner = new Scanner(proxyFile);

            while (scanner.hasNextLine()) {
                result++;
                scanner.nextLine();
            }

            scanner.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

}
