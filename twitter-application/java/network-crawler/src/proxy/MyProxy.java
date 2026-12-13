package proxy;

public class MyProxy {

    private String host;
    private int port;
    private String user;
    private String password;
    private boolean auth;

    public MyProxy(String host, int port){

        this.host=host;
        this.port=port;
    }

    public MyProxy(String host, int port, String user, String password){

        this.auth=true;
        this.host=host;
        this.port=port;
        this.user=user;
        this.password=password;

    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public boolean isAuth() {
        return auth;
    }

    public String toString() {
        return auth ? "Authenticated proxy" : "Proxy";
    }
}
