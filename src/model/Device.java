package model;

public abstract class Device implements Comparable<Device> {
    private final String name;
    private final NetworkAddress address;
    private boolean vulnerable;

    protected Device(String name, String ip, String mac) {
        this(name, ip, mac, false);
    }

    protected Device(String name, String ip, String mac, boolean vulnerable) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Device name cannot be empty");
        }
        this.name = name.strip();
        this.address = new NetworkAddress(ip, mac);
        this.vulnerable = vulnerable;
    }

    public String getName() {
        return name;
    }

    public NetworkAddress getAddress() {
        return address;
    }

    public boolean isVulnerable() {
        return vulnerable;
    }

    public void setVulnerable(boolean vulnerable) {
        this.vulnerable = vulnerable;
    }

    public abstract String getType();

    @Override
    public int compareTo(Device other) {
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return getType() + " | " + name + " | " + address.getIp() + " | " + address.getMac()
                + " | Vulnerable: " + (vulnerable ? "yes" : "no");
    }
}
