package model;

import java.util.Locale;

public final class NetworkAddress {
    private final String ip;
    private final String mac;

    public NetworkAddress(String ip, String mac) throws InvalidAddressException {
        this.ip = validateIp(ip);
        this.mac = normalizeMac(mac);
    }

    private static String validateIp(String ip) {
        if (ip == null || ip.isBlank()) {
            throw new InvalidAddressException("IP address cannot be empty");
        }

        String address = ip.strip();
        String[] parts = address.split("\\.", -1);
        if (parts.length != 4) {
            throw new InvalidAddressException("IPv4 must contain four numbers separated by dots");
        }
        for (String part : parts) {
            if (!part.matches("0|[1-9][0-9]{0,2}") || Integer.parseInt(part) > 255) {
                throw new InvalidAddressException("Use numbers from 0 to 255 without leading zeros");
            }
        }
        return address;
    }

    private static String normalizeMac(String mac) {
        if (mac == null || mac.isBlank()) {
            throw new InvalidAddressException("MAC address cannot be empty");
        }

        String address = mac.strip();
        if (!address.matches("[0-9A-Fa-f]{2}(:[0-9A-Fa-f]{2}){5}")
                && !address.matches("[0-9A-Fa-f]{2}(-[0-9A-Fa-f]{2}){5}")) {
            throw new InvalidAddressException("Use MAC format AA:BB:CC:DD:EE:FF or AA-BB-CC-DD-EE-FF");
        }
        return address.replace('-', ':').toUpperCase(Locale.ROOT);
    }

    public String getIp() {
        return ip;
    }

    public String getMac() {
        return mac;
    }
}
