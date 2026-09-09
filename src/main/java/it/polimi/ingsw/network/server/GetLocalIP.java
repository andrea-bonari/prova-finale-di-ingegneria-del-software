package it.polimi.ingsw.network.server;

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

    /**
     * Returns the local IP address of the server by iterating through the network interfaces and their associated IP addresses. It filters out loopback and inactive interfaces, returning the first IPv4 address found. If no suitable IP address is found, it returns a message indicating that the IP was not found.
     *
     * @return the local IP address or an error message
     * @throws SocketException if an error occurs while accessing network interfaces
     */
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

        return "IP not found";
    }
}
