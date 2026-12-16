import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TcpPingClient {
    public static String sendAndReceive(String host, int port, String message, int timeoutMs) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            socket.setSoTimeout(timeoutMs);

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter writer = new BufferedWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
                writer.write(message);
                writer.write("\n");
                writer.flush();
                return reader.readLine();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        try (var server = new java.net.ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread thread = new Thread(() -> {
                try (Socket client = server.accept()) {
                    var reader = new BufferedReader(
                            new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    var writer = new BufferedWriter(
                            new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8));
                    writer.write("PONG: " + reader.readLine() + "\n");
                    writer.flush();
                } catch (IOException ignored) {
                }
            });
            thread.setDaemon(true);
            thread.start();

            System.out.println(sendAndReceive("127.0.0.1", port, "PING", 2000));
        }
    }
}
