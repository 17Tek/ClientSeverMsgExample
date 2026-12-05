package org.example.clientsevermsgexample;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

/**
 * User 1: connects to User 2's chat server on localhost. Keeps retrying until
 * User 2's window is open, so the two windows can be opened in any order.
 */
public class ClientView extends ChatController {

    @Override
    protected Socket openSocket() throws IOException {
        showSystem("Connecting to User 2 on localhost:" + CHAT_PORT + " ...");
        while (running) {
            try {
                return new Socket(InetAddress.getLoopbackAddress(), CHAT_PORT);
            } catch (IOException e) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return null;
    }
}
