import java.io.*;
import java.net.*;
import java.time.Instant;
import java.util.concurrent.*;

public class TextSocketServer {

    private final int port;
    private final ExecutorService clientPool;

    public TextSocketServer(int port) {
        this.port = port;
        this.clientPool = Executors.newFixedThreadPool(4);
    }

    public void start() {
        System.out.println("TextSocketServer running on port " + port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutdown requested. Closing server...");
            clientPool.shutdownNow();
        }));

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                clientPool.submit(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        String clientInfo = socket.getRemoteSocketAddress().toString();
        System.out.println("Client connected: " + clientInfo + " at " + Instant.now());

        try (Socket s = socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter writer = new PrintWriter(s.getOutputStream(), true)) {

            String message;
            while ((message = reader.readLine()) != null) {
                System.out.println("[" + Instant.now() + "] From " + clientInfo + ": " + message);

                if ("exit".equalsIgnoreCase(message.trim())) {
                    writer.println("Goodbye!");
                    break;
                }

                writer.println("Server acknowledges: " + message);
            }

        } catch (IOException e) {
            System.err.println("Error with client " + clientInfo + ": " + e.getMessage());
        } finally {
            System.out.println("Client disconnected: " + clientInfo + " at " + Instant.now());
        }
    }

    public static void main(String[] args) {
        int port = 5050; // можно менять
        TextSocketServer server = new TextSocketServer(port);
        server.start();
    }
}
