# Jeu de Bingo - Architecture RMI en 3 couches

## Description

Ce projet implémente un jeu de Bingo interactif utilisant une architecture Java en trois couches:
1. **Serveur d'Application (RMI)** - Gère la logique métier du jeu
2. **Gateway (Middleware)** - Gère plusieurs clients simultanément avec multithreading
3. **Client** - Interface utilisateur interactive

## Règles du Jeu

- Le joueur doit prédire les numéros des boules (0 à 9) sortant d'une urne
- Chaque partie consiste en 10 tentatives
- Le tirage se fait **sans remise** (chaque numéro ne peut sortir qu'une fois)
- Score maximal: 10/10
- Plusieurs joueurs peuvent jouer simultanément

## Structure du Projet

```
Bingo/
├── Server/
│   └── src/
│       └── service/
│           ├── IBingoGame.java      (Interface RMI)
│           ├── BingoGameImpl.java   (Implémentation)
│           ├── GameSession.java     (Session de jeu)
│           ├── ScoreRecord.java     (Enregistrement des scores)
│           └── ServerRmi.java       (Point d'entrée serveur)
│
├── Gateway/
│   └── src/
│       └── service/
│           ├── IBingoGame.java      (Interface RMI - copie)
│           ├── GatewayServer.java   (Serveur TCP multithread)
│           └── ClientHandler.java   (Gestionnaire de client)
│
└── Client/
    └── src/
        └── service/
            └── BingoClient.java     (Client interactif)
```

## Instructions d'exécution

### Prérequis
- Java 8 ou supérieur

### Étape 1: Compiler le Serveur
```bash
cd Bingo/Server
javac -d out src/service/*.java
```

### Étape 2: Compiler la Gateway
```bash
cd Bingo/Gateway
javac -d out src/service/*.java
```

### Étape 3: Compiler le Client
```bash
cd Bingo/Client
javac -d out src/service/*.java
```

### Étape 4: Lancer le Serveur RMI (Terminal 1)
```bash
cd Bingo/Server
java -cp out service.ServerRmi
```

### Étape 5: Lancer la Gateway (Terminal 2)
```bash
cd Bingo/Gateway
java -cp out service.GatewayServer
```

### Étape 6: Lancer un ou plusieurs Clients (Terminal 3+)
```bash
cd Bingo/Client
java -cp out service.BingoClient
```

## Menu du Jeu

```
╔═══════════════════════════════════════════════════╗
║              🎱 MENU PRINCIPAL 🎱                 ║
╠═══════════════════════════════════════════════════╣
║  1. 🎮 Jouer au BINGO                             ║
║  2. 🏆 Connaître le meilleur score                ║
║  3. 🚪 Quitter                                    ║
╚═══════════════════════════════════════════════════╝
```

## Ports utilisés

- **RMI Registry**: Port 1099
- **Gateway TCP**: Port 5000

## Architecture Technique

### Couche Serveur (RMI)
- Utilise Java RMI pour exposer les services
- Gère la logique du jeu (urne, tirage, score)
- Stocke l'historique des meilleurs scores
- Thread-safe avec `ConcurrentHashMap` pour les sessions

### Couche Gateway (Middleware)
- Serveur TCP multithread
- Pool de threads (max 10 clients simultanés)
- Protocole de communication texte simple
- Se connecte au serveur RMI

### Couche Client
- Interface console interactive
- Gestion des entrées/sorties utilisateur
- Validation des données

