package org.example.clientsevermsgexample;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * User 2: hosts the chat on localhost and waits for User 1 to connect.
 */
public class ServerView extends ChatController {

    private volatile ServerSocket serverSocket;

    @Override
    protected Socket openSocket() throws IOException {
        // Bind to the loopback address only, so the chat is reachable from localhost only.
        serverSocket = new ServerSocket(CHAT_PORT, 1, InetAddress.getLoopbackAddress());
        showSystem("Waiting for User 1 on localhost:" + CHAT_PORT + " ...");
        try {
            return serverSocket.accept();
        } finally {
            // Only one chat partner; stop accepting further connections.
            serverSocket.close();
        }
    }

    @Override
    public void shutdown() {
        super.shutdown();
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {
        }
    }
}
