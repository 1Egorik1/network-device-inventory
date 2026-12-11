package model;

public class Workstation extends Computer {
    public Workstation(String name, String ip, String mac) {
        super(name, ip, mac);
    }

    public Workstation(String name, String ip, String mac, boolean vulnerable) {
        super(name, ip, mac, vulnerable);
    }

    @Override
    public String getType() {
        return "Workstation";
    }
}
