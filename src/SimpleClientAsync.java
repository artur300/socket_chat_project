import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;

public class SimpleClientAsync {
    public static void main(String[] args) {
        try (Socket s = new Socket("localhost", 7000);
             BufferedReader fromSrv = new BufferedReader(new InputStreamReader(s.getInputStream())); // readLine
             PrintStream toSrv = new PrintStream(s.getOutputStream(), true);
             BufferedReader fromUser = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Connected to " + s.getRemoteSocketAddress());

            // קורא מהשרת כל הזמן ומדפיס למסך (כדי שתראה הודעות של אחרים)
            Thread reader = new Thread(() -> {
                try {
                    String srvMsg;
                    while ((srvMsg = fromSrv.readLine()) != null) {
                        System.out.println(srvMsg);
                    }
                } catch (Exception ignored) {}
            });
            reader.setDaemon(true);
            reader.start();

            // קלט מהמשתמש -> שולח לשרת
            String line;
            while ((line = fromUser.readLine()) != null) {
                toSrv.println(line);
                if ("goodbye".equalsIgnoreCase(line)) break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

