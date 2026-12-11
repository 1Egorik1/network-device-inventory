package model;

public class Router extends Device {
    public Router(String name, String ip, String mac) {
        super(name, ip, mac);
    }

    public Router(String name, String ip, String mac, boolean vulnerable) {
        super(name, ip, mac, vulnerable);
    }

    @Override
    public String getType() {
        return "Router";
    }
}
