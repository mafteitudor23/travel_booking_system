package com.travelagency.network;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ServerConnection {

    private static final String HOST = "localhost";
    private static final int PORT = 55555;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private final BlockingQueue<String> responses = new LinkedBlockingQueue<>();

    private Runnable onNotification;

    public ServerConnection() {
        connect();
    }

    private void connect() {
        try {
            socket = new Socket(HOST, PORT);
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));

            Thread reader = new Thread(this::readLoop);
            reader.setDaemon(true);
            reader.start();

            System.out.println("[CLIENT] Connected to server.");
        } catch (IOException e) {
            System.out.println("[CLIENT] Could not connect: " + e.getMessage());
        }
    }

    private void readLoop() {
        try {
            String line;
            while ((line = in.readLine()) != null) {

                // ✅ ONLY valid responses contain "status"
                if (line.contains("\"status\"")) {
                    responses.offer(line);
                } else {
                    // everything else = notification
                    if (onNotification != null) {
                        onNotification.run();
                    }
                }
            }

        } catch (IOException e) {
            // connection closed
        }
    }

    public void setNotificationListener(Runnable listener) {
        this.onNotification = listener;
    }

    public synchronized String sendRequest(String jsonRequest) {
        if (socket == null || socket.isClosed() || out == null) {
            return "{\"status\":\"ERROR\",\"message\":\"Not connected\"}";
        }

        out.println(jsonRequest);

        try {
            String response = responses.poll(5, TimeUnit.SECONDS);

            if (response == null) {
                return "{\"status\":\"ERROR\",\"message\":\"Timeout\"}";
            }

            return response;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "{\"status\":\"ERROR\",\"message\":\"Interrupted\"}";
        }
    }

    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                System.out.println("[CLIENT] Disconnected.");
            }
        } catch (IOException e) {
            System.out.println("[CLIENT] Error closing connection: " + e.getMessage());
        }
    }
}