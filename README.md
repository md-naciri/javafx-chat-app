# Application Chat avec JavaFX

Application chat en temps réel développée avec JavaFX, les sockets Java et les threads. Cette application permet à plusieurs utilisateurs de se connecter à un serveur central et de communiquer instantanément.

## Fonctionnalités

- **Messagerie temps réel** avec les sockets TCP
- **Support multi-utilisateurs** grâce aux threads
- **Interface moderne** avec JavaFX et bulles de messages
- **Notifications système** pour les connexions/déconnexions

## Architecture

- **ChatServer**: Serveur multi-threadé utilisant les sockets
- **ChatApplication**: Client JavaFX avec interface graphique
- **ConsoleClient**: Client console simple pour les tests

## Utilisation

### Démarrer le serveur
```bash
java -cp target/classes com.chat.server.ChatServer
```

### Lancer le client JavaFX
```bash
mvn javafx:run
```

## Compilation

```bash
mvn clean compile
```

## Technologies

- **JavaFX** pour l'interface utilisateur
- **Sockets Java** pour la communication réseau  
- **Threads** pour la gestion multi-clients
- **Maven** pour la gestion des dépendances