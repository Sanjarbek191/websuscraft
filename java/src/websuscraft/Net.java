package websuscraft;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Very small LAN multiplayer: one host keeps a list of sockets and sends every
 * line to all other players. Lines are plain text, one message per line.
 */
public final class Net implements Closeable {
    private static final class Client {
        final Socket socket;
        final BufferedWriter out;

        Client(Socket socket, BufferedWriter out) {
            this.socket = socket;
            this.out = out;
        }
    }

    public boolean active;
    public boolean host;

    private ServerSocket server;
    private Socket socket;
    private BufferedWriter out;
    private final List<Client> clients = Collections.synchronizedList(new ArrayList<>());
    private final BlockingQueue<String> incoming = new LinkedBlockingQueue<>();
    private volatile boolean closed = true;

    /** Opens a server. Returns the port that was used. */
    public void host(int port) throws IOException {
        close();
        host = true;
        active = true;
        closed = false;
        server = new ServerSocket();
        server.setReuseAddress(true);
        server.bind(new InetSocketAddress(port));
        Thread t = new Thread(() -> {
            try {
                while (!closed) {
                    Socket s = server.accept();
                    s.setTcpNoDelay(true);
                    BufferedWriter bw = new BufferedWriter(
                            new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
                    clients.add(new Client(s, bw));
                    incoming.add("JOINED");
                    readLoop(s);
                }
            } catch (IOException e) {
                if (!closed) incoming.add("ERROR " + e.getMessage());
            }
        }, "wsc-server");
        t.setDaemon(true);
        t.start();
    }

    public void join(String address, int port) throws IOException {
        close();
        host = false;
        Socket s = new Socket();
        s.connect(new InetSocketAddress(address, port), 4000);
        s.setTcpNoDelay(true);
        socket = s;
        out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
        active = true;
        closed = false;
        readLoop(s);
    }

    private void readLoop(Socket s) {
        Thread t = new Thread(() -> {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while (!closed && (line = br.readLine()) != null) {
                    incoming.add(line);
                }
            } catch (IOException e) {
                // the other side closed the game
            }
            incoming.add("LEFT");
        }, "wsc-reader");
        t.setDaemon(true);
        t.start();
    }

    /** Host: to every client. Client: to the server. */
    public void send(String line) {
        if (!active) return;
        if (host) {
            synchronized (clients) {
                for (Client c : clients) write(c, line);
            }
        } else if (out != null) {
            synchronized (this) {
                try {
                    out.write(line);
                    out.write('\n');
                    out.flush();
                } catch (IOException ignored) {
                }
            }
        }
    }

    /** Host: only to the newest client, used for the first world message. */
    public void sendToLast(String line) {
        if (!host) return;
        synchronized (clients) {
            if (clients.isEmpty()) return;
            write(clients.get(clients.size() - 1), line);
        }
    }

    private void write(Client c, String line) {
        try {
            synchronized (c.out) {
                c.out.write(line);
                c.out.write('\n');
                c.out.flush();
            }
        } catch (IOException ignored) {
        }
    }

    public String poll() {
        return incoming.poll();
    }

    public int playerCount() {
        return host ? clients.size() + 1 : 1;
    }

    @Override
    public void close() {
        closed = true;
        active = false;
        try {
            if (server != null) server.close();
        } catch (IOException ignored) {
        }
        server = null;
        synchronized (clients) {
            for (Client c : clients) {
                try {
                    c.socket.close();
                } catch (IOException ignored) {
                }
            }
            clients.clear();
        }
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        }
        socket = null;
        out = null;
        incoming.clear();
    }
}
