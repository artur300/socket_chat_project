import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import javax.sound.sampled.*;
import java.awt.Toolkit;
import java.net.URL;

public class SimpleClientAsync {

    private static Clip joinClip;
    private static Clip msgClip;

    private static Clip loadClipFromResource(String resourcePath) {
        try {
            URL url = SimpleClientAsync.class.getResource(resourcePath);
            if (url == null) throw new IllegalArgumentException("Resource not found: " + resourcePath);
            AudioInputStream ais = AudioSystem.getAudioInputStream(url);
            Clip c = AudioSystem.getClip();
            c.open(ais);
            return c;
        } catch (Exception e) {
            System.err.println("Failed to load sound " + resourcePath + " -> " + e.getMessage());
            return null;
        }
    }


    private static void play(Clip c) {
        try {
            if (c != null) {
                if (c.isRunning()) c.stop();
                c.setFramePosition(0);
                c.start();
            } else {Toolkit.getDefaultToolkit().beep();}

        } catch (Throwable t) {
            try { Toolkit.getDefaultToolkit().beep(); } catch (Throwable ignored) {}
        }
    }

    public static void main(String[] args) {

        joinClip = loadClipFromResource("/sounds/join.wav");
        msgClip  = loadClipFromResource("/sounds/msg.wav");

        try (Socket s = new Socket("localhost", 7000);
             BufferedReader fromSrv = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintStream toSrv = new PrintStream(s.getOutputStream(), true);
             BufferedReader fromUser = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Connected to " + s.getRemoteSocketAddress());


            Thread reader = new Thread(() -> {
                try {
                    String srvMsg;
                    while ((srvMsg = fromSrv.readLine()) != null) {

                        if (srvMsg.contains("] * ")) {
                            play(joinClip);
                        } else if (srvMsg.startsWith("[")) {
                            play(msgClip);
                        }
                        System.out.println(srvMsg);
                    }
                } catch (Exception ignored) {}
            });
            reader.setDaemon(true);
            reader.start();


            if (args.length > 0 && args[0] != null && !args[0].isBlank()) {
                toSrv.println(args[0].trim());
            }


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
