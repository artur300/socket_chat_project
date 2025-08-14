import java.io.DataInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Date;
import java.util.Scanner;

public class SimpleClient {
    public static void main(String[] args) {

        Socket MYsocket=null;
        DataInputStream Read_Data_From_Server;
        DataInputStream Data_FromUser_To_Console;
        PrintStream Data_Send_To_Server;
        String line ="";


            try {
                MYsocket= new Socket("localhost",7000);
                System.out.println(new Date()+"-->Connected to server at "+
                        MYsocket.getLocalAddress() + ":"+ MYsocket.getLocalPort() );

                Read_Data_From_Server= new DataInputStream(MYsocket.getInputStream());
                Data_Send_To_Server= new PrintStream(MYsocket.getOutputStream());
                Data_FromUser_To_Console= new DataInputStream(System.in);

                System.out.println(new Date()+"-->Recieved from server: "+
                        Read_Data_From_Server.readLine());

                while (!line.equals("end")){

                    System.out.println("Enter line: ");
                    line= Data_FromUser_To_Console.readLine();
                    Data_Send_To_Server.println(line);

                    System.out.println(new Date()+"-->Recieved from server: "+
                            Read_Data_From_Server.readLine());

                }

            } catch (Exception e) { System.err.println(e);}
            finally {
                try{
                    MYsocket.close();
                    System.out.println("Client said goodbye" );
                } catch (IOException e) {}

            }
        }
    }
