package client;

import java.io.*;
import java.net.Socket;

public class ChatClient {
    public static void main(String[] args) throws Exception {
        String host = "127.0.0.1"; int port = 5555;
        try (Socket s = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(s.getOutputStream())), true);
             BufferedReader stdin = new BufferedReader(new InputStreamReader(System.in))) {

            // Reader thread for incoming messages
            Thread t = new Thread(() -> {
                try { String m; while ((m = in.readLine()) != null) System.out.println(m); }
                catch (IOException ignored) {}
            });
            t.setDaemon(true); t.start();

            // Send name first
            System.out.print("Your name: ");
            out.println(stdin.readLine());

            // Main loop: read stdin and send
            String line;
            while ((line = stdin.readLine()) != null) {
                out.println(line);
                if ("/quit".equalsIgnoreCase(line)) break;
            }
        }
    }
}
