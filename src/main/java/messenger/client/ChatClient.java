package messenger.client;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;
public class ChatClient {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {
            System.out.println("Connected to " + host + ":" + port);
            Thread listener = new Thread(new ServerListener(in));
            listener.setDaemon(true);
            listener.start();

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                out.println(line);
                if (line.trim().equalsIgnoreCase("QUIT")) {
                    listener.join(1000);
                    break;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            System.out.println("Cannot connect to " + host + ":" + port + ". Is the server running?");
        }
    }}
