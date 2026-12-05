package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * Shared chat logic for both chat windows. Subclasses only decide how the
 * socket is obtained (accepting as a server or connecting as a client).
 * Once connected, a background thread reads incoming messages and shows them
 * in real time, while the Send button / Enter key writes outgoing messages.
 */
public abstract class ChatController {

    /** Port used by the chat (6666 is already used by the Client/Server demo). */
    static final int CHAT_PORT = 6667;

    @FXML
    protected Button button_send;
    @FXML
    protected TextField tf_message;
    @FXML
    protected ScrollPane sp_main;
    @FXML
    protected VBox vbox_messages;

    private volatile Socket socket;
    private volatile DataOutputStream out;
    protected volatile boolean running = true;

    @FXML
    public void initialize() {
        // Keep the view scrolled to the newest message.
        vbox_messages.heightProperty().addListener((obs, oldH, newH) -> sp_main.setVvalue(1.0));
        vbox_messages.setSpacing(6);
        vbox_messages.setPadding(new Insets(6));
        setConnected(false);

        Thread t = new Thread(this::connectAndListen, getClass().getSimpleName() + "-net");
        t.setDaemon(true);
        t.start();
    }

    /** Blocks until a socket to the other user is available. */
    protected abstract Socket openSocket() throws IOException;

    private void connectAndListen() {
        try {
            Socket s = openSocket();
            if (s == null) return;
            socket = s;
            out = new DataOutputStream(s.getOutputStream());
            DataInputStream in = new DataInputStream(s.getInputStream());
            Platform.runLater(() -> setConnected(true));
            showSystem("Connected! You can start chatting.");

            while (running) {
                String msg = in.readUTF();
                Platform.runLater(() -> addMessage(msg, false));
            }
        } catch (IOException e) {
            if (running) showSystem(socket == null ? "Error: " + e.getMessage() : "The other user left the chat.");
        } finally {
            Platform.runLater(() -> setConnected(false));
            closeQuietly();
        }
    }

    @FXML
    void sendMessage(ActionEvent event) {
        String text = tf_message.getText().trim();
        if (text.isEmpty() || out == null) return;
        try {
            out.writeUTF(text);
            out.flush();
            addMessage(text, true);
            tf_message.clear();
        } catch (IOException e) {
            showSystem("Failed to send: " + e.getMessage());
        }
    }

    private void setConnected(boolean connected) {
        button_send.setDisable(!connected);
        tf_message.setDisable(!connected);
        if (connected) tf_message.requestFocus();
    }

    private void addMessage(String text, boolean mine) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(280);
        bubble.setPadding(new Insets(5, 10, 5, 10));
        bubble.setStyle(mine
                ? "-fx-background-color: #0b84ff; -fx-text-fill: white; -fx-background-radius: 12;"
                : "-fx-background-color: #e5e5ea; -fx-text-fill: black; -fx-background-radius: 12;");
        HBox row = new HBox(bubble);
        row.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        vbox_messages.getChildren().add(row);
    }

    protected void showSystem(String text) {
        Platform.runLater(() -> {
            Label label = new Label(text);
            label.setStyle("-fx-text-fill: gray; -fx-font-style: italic;");
            HBox row = new HBox(label);
            row.setAlignment(Pos.CENTER);
            vbox_messages.getChildren().add(row);
        });
    }

    /** Called when the window is closed. */
    public void shutdown() {
        running = false;
        closeQuietly();
    }

    protected void closeQuietly() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        }
    }
}
