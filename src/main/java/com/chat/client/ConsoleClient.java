package com.chat.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ConsoleClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9092;
    
    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             Scanner scanner = new Scanner(System.in)) {
            
            System.out.println("Connected to chat server");
            
            BufferedReader serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter serverWriter = new PrintWriter(socket.getOutputStream(), true);
            
            System.out.print("Enter your username: ");
            String username = scanner.nextLine();
            serverWriter.println(username);
            
            Thread messageListener = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = serverReader.readLine()) != null) {
                        System.out.println(serverMessage);
                    }
                } catch (IOException e) {
                    System.out.println("Connection to server lost");
                }
            });
            
            messageListener.setDaemon(true);
            messageListener.start();
            
            System.out.println("Type your messages (type 'quit' to exit):");
            String userMessage;
            while (!(userMessage = scanner.nextLine()).equalsIgnoreCase("quit")) {
                serverWriter.println(username + ": " + userMessage);
            }
            
        } catch (IOException e) {
            System.err.println("Error connecting to server: " + e.getMessage());
        }
    }
}