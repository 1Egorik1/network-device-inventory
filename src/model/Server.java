package model;

public class Server extends Computer {
    public Server(String name, String ip, String mac) {
        super(name, ip, mac);
    }

    public Server(String name, String ip, String mac, boolean vulnerable) {
        super(name, ip, mac, vulnerable);
    }

    @Override
    public String getType() {
        return "Server";
    }
}
