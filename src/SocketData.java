import java.io.DataInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;

public class SocketData {
    private final Socket socket;
    private final DataInputStream inputStream;
    private final PrintStream outputStream;
    private final String clientAddress;

    public SocketData(Socket socket) throws IOException {
        this.socket = socket;
        this.inputStream  = new DataInputStream(socket.getInputStream());
        this.outputStream = new PrintStream(socket.getOutputStream(), true);
        this.clientAddress = socket.getInetAddress() + ":" + socket.getPort();
    }

    public Socket getSocket() { return socket; }
    public DataInputStream getInputStream() { return inputStream; }
    public PrintStream getOutputStream() { return outputStream; }
    public String getClientAddress() { return clientAddress; }
}

