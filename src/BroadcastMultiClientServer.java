import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;
import java.util.Vector;

public class BroadcastMultiClientServer {
    // שקף 15: אוסף של כל החיבורים
    static final Vector<SocketData> allConnections = new Vector<>();

    public static void main(String[] args) throws IOException {
        final ServerSocket server = new ServerSocket(7000);
        System.out.println(new Date() + " --> Server waits for clients...");

        // שקפים 10–11: לולאת accept ו-thread לכל קליינט
        while (true) {
            final Socket socket = server.accept(); // blocking
            new Thread(() -> handleClient(socket)).start();
        }
    }

    // שקפים 11, 16: טיפול בלקוח יחיד בתוך ה-thread
    private static void handleClient(Socket socket) {
        try {
            SocketData current = new SocketData(socket);
            allConnections.add(current);

            System.out.println(new Date() + " --> Client connected from " + current.getClientAddress());
            current.getOutputStream().println("Welcome to server! Type 'goodbye' to quit.");

            String line = "";
            while (!"goodbye".equalsIgnoreCase(line)) {
                line = current.getInputStream().readLine();   // readLine() מהמצגת
                if (line == null) break;
                sendBroadcastMessage(line, current);          // שקף 15–16: broadcast
                System.out.println(new Date() + " --> Received from " +
                        current.getClientAddress() + ": " + line);
            }
        } catch (Exception ignored) {
        } finally {
            try { socket.close(); } catch (Exception ignored) {}
        }
    }

    // שקף 15: שליחת הודעה לכל הקליינטים
    public static void sendBroadcastMessage(String msg, SocketData sender) {
        for (SocketData sd : allConnections) {
            try {
                if (sd.getSocket().isConnected()) {
                    sd.getOutputStream().println(sender.getClientAddress() + " @ " + msg);
                }
            } catch (Exception ignored) {}
        }
    }
}

