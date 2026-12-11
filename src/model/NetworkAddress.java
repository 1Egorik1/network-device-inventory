package model;

public final class NetworkAddress {
    private final String ip;
    private final String mac;

    public NetworkAddress(String ip, String mac) {
        if (ip == null || ip.isBlank()) {
            throw new IllegalArgumentException("IP address cannot be empty");
        }
        if (mac == null || mac.isBlank()) {
            throw new IllegalArgumentException("MAC address cannot be empty");
        }
        this.ip = ip.strip();
        this.mac = mac.strip();
    }

    public String getIp() {
        return ip;
    }

    public String getMac() {
        return mac;
    }
}
