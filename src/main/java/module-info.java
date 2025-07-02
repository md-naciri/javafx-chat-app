module javafx.chat {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    
    exports com.chat.client;
    exports com.chat.server;
}