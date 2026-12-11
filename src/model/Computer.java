package model;

public abstract class Computer extends Device {
    protected Computer(String name, String ip, String mac) {
        super(name, ip, mac);
    }

    protected Computer(String name, String ip, String mac, boolean vulnerable) {
        super(name, ip, mac, vulnerable);
    }
}
