import java.io.*;
import java.net.*;

public class TextSocketClient {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java TextSocketClient <host> <port>");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);

        try (Socket socket = new Socket(host, port);
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("Connected to server at " + host + ":" + port);

            String userInput;
            while (true) {
                System.out.print("Enter message ('exit' to quit): ");
                userInput = console.readLine();

                if ("exit".equalsIgnoreCase(userInput)) {
                    writer.println("exit");
                    break;
                }

                writer.println(userInput);
                String serverResponse = serverReader.readLine();
                System.out.println("Server response: " + serverResponse);
            }

            System.out.println("Disconnected from server.");

        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}
