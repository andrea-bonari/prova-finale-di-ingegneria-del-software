package it.polimi.ingsw.Network.server;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;


/**
 * Helper class to get the local IP address of the server, and printing it to the screen to facilitate
 * the connection process
 */
public class GetLocalIP {
    public static String getLocalIP() throws SocketException {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

        while (interfaces.hasMoreElements()) {
            NetworkInterface iface = interfaces.nextElement();

            if (iface.isLoopback() || !iface.isUp()) continue;

            Enumeration<InetAddress> addresses = iface.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();

                if (addr.getClass().equals(Inet4Address.class)) {
                    return addr.getHostAddress();
                }
            }
        }

        return "IP non trovato";
    }
}
