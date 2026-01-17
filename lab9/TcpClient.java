import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * TCP Client for testing Android Socket Server
 * Usage: java TcpClient <host> <port>
 * Example: java TcpClient 10.0.2.2 8089 (for emulator)
 *          java TcpClient localhost 8089 (with port forwarding)
 */
public class TcpClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 8089;

        if (args.length >= 1) {
            host = args[0];
        }
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number, using default: " + port);
            }
        }

        System.out.println("=================================");
        System.out.println("TCP Client - Android Server Test");
        System.out.println("=================================");
        System.out.println("Connecting to " + host + ":" + port + "...");

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to server!");
            System.out.println();

            // Start a thread to read server responses
            Thread readerThread = new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        System.out.println("[Server]: " + response);
                    }
                } catch (Exception e) {
                    System.out.println("Disconnected from server.");
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();

            // Main loop - send messages
            System.out.println("Type messages to send (type 'exit' to quit):");
            System.out.println("---------------------------------------------");

            while (true) {
                System.out.print("> ");
                String message = scanner.nextLine();

                if ("exit".equalsIgnoreCase(message)) {
                    System.out.println("Goodbye!");
                    break;
                }

                out.println(message);
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.err.println();
            System.err.println("Make sure:");
            System.err.println("1. The Android server is running");
            System.err.println("2. Port forwarding is set up: adb forward tcp:8089 tcp:8089");
            System.err.println("3. The emulator is running");
        }
    }
}
