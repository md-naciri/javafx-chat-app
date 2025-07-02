package com.chat.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ChatApplication extends Application {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 9092;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    
    private VBox messagesContainer;
    private ScrollPane messagesScrollPane;
    private TextField messageInput;
    private TextField nameInput;
    private Button sendButton;
    private Stage primaryStage;
    private String username;
    private Socket connection;
    private PrintWriter messageWriter;
    private BufferedReader messageReader;
    
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setTitle("Chat Application");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(450);
        primaryStage.setMinHeight(350);
        
        showLoginScreen();
        
        primaryStage.setOnCloseRequest(event -> {
            closeConnection();
            Platform.exit();
        });
    }
    
    private void showLoginScreen() {
        VBox loginContainer = new VBox(20);
        loginContainer.setAlignment(Pos.CENTER);
        loginContainer.setPadding(new Insets(40));
        loginContainer.setStyle("-fx-background-color: #f8f9fa;");
        
        Label titleLabel = new Label("Welcome to Chat");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label nameLabel = new Label("Enter your username:");
        nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");
        
        nameInput = new TextField();
        nameInput.setPromptText("Username");
        nameInput.setMaxWidth(280);
        nameInput.setStyle("-fx-font-size: 14px; -fx-padding: 10px; -fx-border-radius: 8px; -fx-background-radius: 8px;");
        
        Button joinButton = createStyledButton("Join Chat", "#3498db");
        joinButton.setOnAction(e -> handleLogin());
        nameInput.setOnAction(e -> handleLogin());
        
        loginContainer.getChildren().addAll(titleLabel, nameLabel, nameInput, joinButton);
        
        Scene loginScene = new Scene(loginContainer, 400, 300);
        primaryStage.setScene(loginScene);
        primaryStage.show();
        
        Platform.runLater(() -> nameInput.requestFocus());
    }
    
    private void handleLogin() {
        String name = nameInput.getText().trim();
        if (!name.isEmpty()) {
            username = name;
            showChatScreen();
            connectToServer();
        } else {
            showAlert("Please enter a valid username");
        }
    }
    
    private void showChatScreen() {
        BorderPane chatLayout = new BorderPane();
        chatLayout.setStyle("-fx-background-color: #ecf0f1;");
        
        VBox headerContainer = new VBox();
        headerContainer.setStyle("-fx-background-color: #34495e; -fx-padding: 15px;");
        
        Label headerTitle = new Label("Chat Room");
        headerTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Label userInfo = new Label("Logged in as: " + username);
        userInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #bdc3c7;");
        
        headerContainer.getChildren().addAll(headerTitle, userInfo);
        
        messagesContainer = new VBox(8);
        messagesContainer.setPadding(new Insets(15));
        
        messagesScrollPane = new ScrollPane(messagesContainer);
        messagesScrollPane.setFitToWidth(true);
        messagesScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        messagesScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        messagesScrollPane.setStyle("-fx-background: #ecf0f1; -fx-background-color: #ecf0f1;");
        
        HBox inputContainer = createInputArea();
        
        chatLayout.setTop(headerContainer);
        chatLayout.setCenter(messagesScrollPane);
        chatLayout.setBottom(inputContainer);
        
        Scene chatScene = new Scene(chatLayout, 600, 500);
        primaryStage.setScene(chatScene);
    }
    
    private HBox createInputArea() {
        HBox inputArea = new HBox(10);
        inputArea.setPadding(new Insets(15));
        inputArea.setAlignment(Pos.CENTER);
        inputArea.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-width: 1px 0 0 0;");
        
        messageInput = new TextField();
        messageInput.setPromptText("Type your message...");
        messageInput.setStyle("-fx-font-size: 14px; -fx-padding: 12px; -fx-border-radius: 20px; -fx-background-radius: 20px; -fx-border-color: #bdc3c7;");
        HBox.setHgrow(messageInput, Priority.ALWAYS);
        
        sendButton = createStyledButton("Send", "#27ae60");
        sendButton.setOnAction(e -> sendMessage());
        messageInput.setOnAction(e -> sendMessage());
        
        inputArea.getChildren().addAll(messageInput, sendButton);
        return inputArea;
    }
    
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-padding: 12px 20px; -fx-border-radius: 20px; -fx-background-radius: 20px; " +
            "-fx-cursor: hand; -fx-font-size: 14px;", color
        ));
        
        button.setOnMouseEntered(e -> button.setStyle(button.getStyle() + "-fx-opacity: 0.8;"));
        button.setOnMouseExited(e -> button.setStyle(button.getStyle().replace("-fx-opacity: 0.8;", "")));
        
        return button;
    }
    
    private void connectToServer() {
        new Thread(() -> {
            try {
                connection = new Socket(SERVER_HOST, SERVER_PORT);
                messageReader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                messageWriter = new PrintWriter(connection.getOutputStream(), true);
                
                messageWriter.println(username);
                displaySystemMessage("Connected to chat server");
                
                String incomingMessage;
                while ((incomingMessage = messageReader.readLine()) != null) {
                    processIncomingMessage(incomingMessage);
                }
            } catch (IOException e) {
                Platform.runLater(() -> displaySystemMessage("Connection failed: " + e.getMessage()));
            }
        }).start();
    }
    
    private void processIncomingMessage(String message) {
        if (message.startsWith("---")) {
            String systemMsg = message.replace("---", "").trim();
            if (!systemMsg.contains(username)) {
                displaySystemMessage(systemMsg);
            }
        } else {
            boolean isOwnMessage = message.startsWith(username + ":");
            displayChatMessage(message, isOwnMessage);
        }
    }
    
    private void sendMessage() {
        String message = messageInput.getText().trim();
        if (!message.isEmpty() && messageWriter != null) {
            messageWriter.println(username + ": " + message);
            messageInput.clear();
        }
    }
    
    private void displayChatMessage(String message, boolean isOwnMessage) {
        Platform.runLater(() -> {
            HBox messageContainer = new HBox();
            messageContainer.setPadding(new Insets(5, 0, 5, 0));
            
            if (isOwnMessage) {
                VBox messageBubble = createMessageBubble(message, "#3498db", "#ffffff");
                messageContainer.getChildren().add(messageBubble);
                messageContainer.setAlignment(Pos.CENTER_RIGHT);
            } else {
                String senderName = message.split(":")[0];
                Label avatarLabel = createAvatar(senderName);
                VBox messageBubble = createMessageBubble(message, "#ffffff", "#2c3e50");
                
                messageContainer.getChildren().addAll(avatarLabel, messageBubble);
                messageContainer.setAlignment(Pos.CENTER_LEFT);
                messageContainer.setSpacing(10);
            }
            
            messagesContainer.getChildren().add(messageContainer);
            scrollToBottom();
        });
    }
    
    private VBox createMessageBubble(String message, String bgColor, String textColor) {
        VBox bubble = new VBox(5);
        bubble.setMaxWidth(350);
        bubble.setPadding(new Insets(10, 15, 10, 15));
        bubble.setStyle(String.format(
            "-fx-background-color: %s; -fx-background-radius: 18px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 0, 2);",
            bgColor
        ));
        
        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setStyle(String.format("-fx-text-fill: %s; -fx-font-size: 14px;", textColor));
        
        Label timeLabel = new Label(LocalTime.now().format(TIME_FORMAT));
        timeLabel.setStyle(String.format("-fx-text-fill: %s; -fx-font-size: 11px; -fx-opacity: 0.7;", textColor));
        timeLabel.setAlignment(Pos.CENTER_RIGHT);
        
        bubble.getChildren().addAll(messageLabel, timeLabel);
        return bubble;
    }
    
    private Label createAvatar(String name) {
        Label avatar = new Label(name.substring(0, 1).toUpperCase());
        avatar.setMinSize(35, 35);
        avatar.setMaxSize(35, 35);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle(
            "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-font-size: 16px; -fx-background-radius: 50%;"
        );
        return avatar;
    }
    
    private void displaySystemMessage(String message) {
        Platform.runLater(() -> {
            Label systemLabel = new Label(message);
            systemLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #7f8c8d; -fx-font-size: 13px;");
            
            HBox systemContainer = new HBox(systemLabel);
            systemContainer.setAlignment(Pos.CENTER);
            systemContainer.setPadding(new Insets(10, 0, 10, 0));
            
            messagesContainer.getChildren().add(systemContainer);
            scrollToBottom();
        });
    }
    
    private void scrollToBottom() {
        Platform.runLater(() -> {
            messagesScrollPane.layout();
            messagesScrollPane.setVvalue(1.0);
        });
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void closeConnection() {
        try {
            if (messageWriter != null) messageWriter.close();
            if (messageReader != null) messageReader.close();
            if (connection != null) connection.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}