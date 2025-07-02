package com.chat.server;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private BufferedReader messageReader;
    private PrintWriter messageWriter;
    private String clientName;
    private boolean isConnected;
    
    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        this.isConnected = true;
        
        try {
            this.messageReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.messageWriter = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        } catch (IOException e) {
            System.err.println("Error initializing client connection: " + e.getMessage());
            closeConnection();
        }
    }
    
    @Override
    public void run() {
        try {
            clientName = messageReader.readLine();
            if (clientName == null || clientName.trim().isEmpty()) {
                closeConnection();
                return;
            }
            
            System.out.println(clientName + " joined the chat");
            ChatServer.broadcastSystemMessage(clientName + " has joined the chat");
            
            String incomingMessage;
            while (isConnected && (incomingMessage = messageReader.readLine()) != null) {
                System.out.println("Message from " + clientName + ": " + incomingMessage);
                ChatServer.broadcastMessage(incomingMessage, this);
            }
        } catch (SocketException e) {
            System.out.println(clientName + " disconnected unexpectedly");
        } catch (IOException e) {
            System.err.println("Error handling client " + clientName + ": " + e.getMessage());
        } finally {
            handleDisconnection();
        }
    }
    
    public void sendMessage(String message) {
        if (isConnected && messageWriter != null) {
            messageWriter.println(message);
        }
    }
    
    public void sendSystemMessage(String message) {
        if (isConnected && messageWriter != null) {
            messageWriter.println("--- " + message + " ---");
        }
    }
    
    private void handleDisconnection() {
        if (clientName != null) {
            System.out.println(clientName + " left the chat");
            ChatServer.broadcastSystemMessage(clientName + " has left the chat");
        }
        ChatServer.removeClient(this);
        closeConnection();
    }
    
    private void closeConnection() {
        isConnected = false;
        try {
            if (messageReader != null) messageReader.close();
            if (messageWriter != null) messageWriter.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    public String getClientName() {
        return clientName;
    }
    
    public boolean isConnected() {
        return isConnected;
    }
}