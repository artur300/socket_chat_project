import java.io.DataInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Date;

public class SimpleServer {
    public static void main(String[] args)  throws IOException{

        final ServerSocket server = new ServerSocket(7000);

        Socket MYsocket=null;
        DataInputStream InPutStream;
        PrintStream OutPutStream;
        String line ="";

        try {
            System.out.println(new Date()+"-->Server waits for clients... ");
            MYsocket=server.accept();
            System.out.println(new Date()+"-->Client connected from "+
                    MYsocket.getInetAddress() + ":"+ MYsocket.getPort() );

            InPutStream= new DataInputStream(MYsocket.getInputStream());
            OutPutStream = new PrintStream(MYsocket.getOutputStream());
            OutPutStream.println("Welcome to server! ");

            while (!line.equals("end")){
                line= InPutStream.readLine();
                String response;
                switch (line.trim().toLowerCase()) {
                    case "hi":
                        response = "Hello there!";
                        break;
                    case "time":
                        response = "Current time: " + new Date();
                        break;
                    case "bye":
                        response = "Goodbye!";
                        break;
                    default:
                        // אם לא אחת משלוש המילים – מחזיר Echo
                        response = "Echo: " + line;
                        break;
                }
                OutPutStream.println(response);

                System.out.println(new Date()+"-->Recieved from Client: " + line);
            }

        } catch (Exception e) { System.err.println(e);}
        finally {
        }
    }
}
