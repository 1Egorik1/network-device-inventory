package model;

public class Switch extends Device {
    public Switch(String name, String ip, String mac) {
        super(name, ip, mac);
    }

    public Switch(String name, String ip, String mac, boolean vulnerable) {
        super(name, ip, mac, vulnerable);
    }

    @Override
    public String getType() {
        return "Switch";
    }
}
