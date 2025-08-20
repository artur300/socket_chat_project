import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;
import java.util.Vector;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class BroadcastMultiClientServer {

    static final Vector<SocketData> allConnections = new Vector<>();
    private static final List<String> allowedNames = Arrays.asList("BOB", "JACK", "ALICE");
    private static final Map<SocketData, String> userNames = new ConcurrentHashMap<>();
    private static final SimpleDateFormat TS = new SimpleDateFormat("HH:mm");


    public static void main(String[] args) throws IOException {
        final ServerSocket server = new ServerSocket(7000);
        System.out.println(new Date() + " --> Server waits for clients...");


        while (true) {
            final Socket socket = server.accept();
            new Thread(() -> handleClient(socket)).start();
        }
    }


    private static void handleClient(Socket socket) {
        SocketData current = null;
        try {
            current = new SocketData(socket);
            allConnections.add(current);
            System.out.println(new Date() + " --> Client connected from " + current.getClientAddress());
            negotiateName(current);
            broadcastSys(getDisplayName(current) + " joined the chat.");
            String line = "";

            while (!"goodbye".equalsIgnoreCase(line)) {
                line = current.getInputStream().readLine();
                if (line == null) break;

                if (line.startsWith("/name ")) {
                    String requested = line.substring(6).trim().toUpperCase();
                    if (!allowedNames.contains(requested)) {
                        current.getOutputStream().println("✖ Username not in allowed list: " + allowedNames);
                    } else if (!isNameFree(requested)) {
                        current.getOutputStream().println("✖ Username already taken. Choose another from: " + allowedNames);
                    } else {
                        String old = getDisplayName(current);
                        userNames.put(current, requested);
                        current.getOutputStream().println("✔ Name changed to: " + requested);
                        broadcastSys(old + " is now known as " + requested + ".");
                    }
                    continue;
                }

                sendBroadcastMessage(line, current);
                System.out.println(new Date() + " --> Received from " +
                        getDisplayName(current) + ": " + line);
            }
        } catch (Exception ignored) {
        } finally {
            try {

                if (current != null) {
                    String leaving = getDisplayName(current);
                    if (leaving != null) {
                        broadcastSys(leaving + " left the chat.");
                    }
                    userNames.remove(current);
                    allConnections.remove(current);
                }
                socket.close();
            } catch (Exception ignored) {}
        }
    }


    private static void negotiateName(SocketData sd) throws IOException {
        while (true) {
            sd.getOutputStream().println("Enter your username (allowed: " + allowedNames + "):");
            String name = sd.getInputStream().readLine();
            if (name == null) throw new IOException("Client closed before sending name.");
            name = name.trim().toUpperCase();

            if (!allowedNames.contains(name)) {
                sd.getOutputStream().println("✖ Username not allowed. Choose from: " + allowedNames);
                continue;
            }
            if (!isNameFree(name)) {
                sd.getOutputStream().println("✖ Username already taken. Choose another from: " + allowedNames);
                continue;
            }

            userNames.put(sd, name);
            sd.getOutputStream().println("Welcome, " + name + "! Type 'goodbye' to quit.");
            return;
        }
    }


    private static boolean isNameFree(String name) {
        for (String n : userNames.values()) {
            if (name.equalsIgnoreCase(n)) return false;
        }
        return true;
    }


    private static String getDisplayName(SocketData sd) {
        String n = userNames.get(sd);
        return (n != null) ? n : sd.getClientAddress();
    }

    public static void sendBroadcastMessage(String msg, SocketData sender) {

        String line = "[" + TS.format(new Date()) + "] " + getDisplayName(sender) + ": " + msg;
        for (SocketData sd : allConnections) {
            try {
                if (sd.getSocket().isConnected()) {
                    sd.getOutputStream().println(line);
                }
            } catch (Exception ignored) {}
        }
    }


    private static void broadcastSys(String sysMsg) {
        String line = "[" + TS.format(new Date()) + "] * " + sysMsg;
        for (SocketData sd : allConnections) {
            try {
                if (sd.getSocket().isConnected()) {
                    sd.getOutputStream().println(line);
                }
            } catch (Exception ignored) {}
        }
    }
}

