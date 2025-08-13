package server;

import java.io.*;
import java.net.*;
import java.util.List;
import java.util.concurrent.*;

public class ChatServer {
    private final int port;
    private final ExecutorService pool = Executors.newCachedThreadPool();
    private final CopyOnWriteArrayList<Client> clients = new CopyOnWriteArrayList<>();

    record Client(String name, Socket socket, PrintWriter out) {}

    public ChatServer(int port) { this.port = port; }

    public void start() throws IOException {
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Server listening on " + port);
            while (true) {
                Socket s = server.accept();
                pool.submit(() -> handleClient(s));
            }
        }
    }

    private void handleClient(Socket s) {
        try (s; var in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             var out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(s.getOutputStream())), true)) {

            out.println("Enter your name:");
            String name = in.readLine();
            var client = new Client(name, s, out);
            clients.add(client);
            broadcast("** " + name + " joined **");

            String line;
            while ((line = in.readLine()) != null) {
                if (line.equalsIgnoreCase("/quit")) break;
                broadcast("[" + name + "]: " + line);
            }
        } catch (IOException ignored) {
        } finally {
            clients.removeIf(c -> c.socket().isClosed());
        }
    }

    private void broadcast(String msg) {
        for (Client c : clients) {
            try { c.out().println(msg); } catch (Exception ignored) {}
        }
        System.out.println(msg);
    }

    public static void main(String[] args) throws Exception {
        new ChatServer(5555).start();
    }
}
