package service;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Client pour le jeu Bingo.
 * Ce client se connecte à la Gateway pour jouer au Bingo.
 * Gère l'interface utilisateur avec un menu interactif.
 */
public class BingoClient {

 private static final String GATEWAY_HOST = "localhost";
 private static final int GATEWAY_PORT = 5000;

 private Socket socket;
 private BufferedReader in;
 private PrintWriter out;
 private Scanner scanner;
 private String sessionId;
 private boolean connected;
 private boolean gameStarted;

 /**
  * Constructeur de BingoClient.
  */
 public BingoClient() {
  this.scanner = new Scanner(System.in);
  this.connected = false;
  this.gameStarted = false;
 }

 /**
  * Établit la connexion avec la Gateway.
  * 
  * @return true si la connexion est établie
  */
 public boolean connect() {
  try {
   System.out.println("Connexion à la Gateway...");
   socket = new Socket(GATEWAY_HOST, GATEWAY_PORT);
   in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
   out = new PrintWriter(socket.getOutputStream(), true);
   connected = true;

   // Lire le message de bienvenue
   readWelcomeMessage();

   return true;
  } catch (IOException e) {
   System.err.println("Erreur de connexion: " + e.getMessage());
   System.err.println("Assurez-vous que le serveur et la Gateway sont démarrés.");
   return false;
  }
 }

 /**
  * Lit et affiche le message de bienvenue.
  */
 private void readWelcomeMessage() throws IOException {
  String line;
  while ((line = in.readLine()) != null) {
   if (line.equals("END_WELCOME")) {
    break;
   }
   if (line.startsWith("WELCOME|")) {
    System.out.println(line.substring(8));
   }
  }
 }

 /**
  * Démarre l'interface utilisateur interactive.
  */
 public void startInteractiveMode() {
  if (!connected) {
   System.err.println("Non connecté à la Gateway.");
   return;
  }

  boolean running = true;

  while (running) {
   displayMainMenu();

   int choice = readIntInput("Votre choix: ", 1, 3);

   switch (choice) {
    case 1:
     playGame();
     break;
    case 2:
     showBestScore();
     break;
    case 3:
     running = false;
     quit();
     break;
   }
  }
 }

 /**
  * Affiche le menu principal.
  */
 private void displayMainMenu() {
  System.out.println();
  System.out.println("╔═══════════════════════════════════════════════════╗");
  System.out.println("║              🎱 MENU PRINCIPAL 🎱                 ║");
  System.out.println("╠═══════════════════════════════════════════════════╣");
  System.out.println("║  1. 🎮 Jouer au BINGO                             ║");
  System.out.println("║  2. 🏆 Connaître le meilleur score                ║");
  System.out.println("║  3. 🚪 Quitter                                    ║");
  System.out.println("╚═══════════════════════════════════════════════════╝");
 }

 /**
  * Lance une partie de Bingo.
  */
 private void playGame() {
  System.out.println();
  System.out.print("Entrez votre nom: ");
  String playerName = scanner.nextLine().trim();

  if (playerName.isEmpty()) {
   playerName = "Joueur";
  }

  // Démarrer la partie
  out.println("START|" + playerName);

  try {
   // Lire la réponse du serveur
   String response;
   while ((response = in.readLine()) != null) {
    if (response.startsWith("SESSION|")) {
     sessionId = response.substring(8);
     gameStarted = true;
    } else if (response.startsWith("INFO|")) {
     System.out.println("\n" + response.substring(5));
     break;
    } else if (response.startsWith("ERROR|")) {
     System.err.println("Erreur: " + response.substring(6));
     return;
    }
   }

   // Boucle de jeu
   playGameLoop();

  } catch (IOException e) {
   System.err.println("Erreur de communication: " + e.getMessage());
  }
 }

 /**
  * Boucle principale du jeu.
  */
 private void playGameLoop() throws IOException {
  boolean gameOver = false;

  while (!gameOver) {
   System.out.println();
   System.out.println("┌─────────────────────────────────────┐");
   System.out.println("│     FAIRE UNE PRÉDICTION (0-9)      │");
   System.out.println("│     ou tapez -1 pour terminer       │");
   System.out.println("└─────────────────────────────────────┘");

   int prediction = readIntInput("Votre prédiction: ", -1, 9);

   if (prediction == -1) {
    // Terminer la partie
    endGame();
    gameOver = true;
    continue;
   }

   // Envoyer la prédiction
   out.println("GUESS|" + prediction);

   // Lire la réponse
   String response;
   while ((response = in.readLine()) != null) {
    if (response.startsWith("RESULT|")) {
     // Décoder les retours à la ligne
     String result = response.substring(7).replace("<<NL>>", "\n");
     System.out.println(result);
     // Continuer pour lire END_TURN ou GAMEOVER
    } else if (response.startsWith("GAMEOVER|")) {
     System.out.println("\n" + response.substring(9));
     gameOver = true;
     endGame();
     break;
    } else if (response.equals("END_TURN")) {
     // Fin du tour, continuer le jeu
     break;
    } else if (response.startsWith("ERROR|")) {
     System.err.println("Erreur: " + response.substring(6));
     break;
    } else {
     break;
    }
   }
  }

  gameStarted = false;
 }

 /**
  * Termine la partie en cours.
  */
 private void endGame() throws IOException {
  if (sessionId != null) {
   out.println("END");

   String response;
   while ((response = in.readLine()) != null) {
    if (response.startsWith("FINAL|")) {
     // Décoder les retours à la ligne
     String finalResult = response.substring(6).replace("<<NL>>", "\n");
     System.out.println(finalResult);
     break;
    } else if (response.startsWith("ERROR|")) {
     System.err.println("Erreur: " + response.substring(6));
     break;
    } else {
     break;
    }
   }

   sessionId = null;
  }
 }

 /**
  * Affiche le meilleur score et le tableau des scores.
  */
 private void showBestScore() {
  try {
   // Demander le meilleur score
   out.println("BESTSCORE");

   String response;
   while ((response = in.readLine()) != null) {
    if (response.startsWith("BESTSCORE|")) {
     System.out.println("\n" + response.substring(10));
     break;
    } else if (response.startsWith("ERROR|")) {
     System.err.println("Erreur: " + response.substring(6));
     break;
    }
   }

   // Demander le tableau des scores
   out.println("TOPSCORES");

   System.out.println();
   while ((response = in.readLine()) != null) {
    if (response.equals("END_TOPSCORES")) {
     break;
    }
    if (response.startsWith("TOPSCORES|")) {
     System.out.println(response.substring(10));
    }
   }

  } catch (IOException e) {
   System.err.println("Erreur de communication: " + e.getMessage());
  }
 }

 /**
  * Quitte le jeu proprement.
  */
 private void quit() {
  try {
   out.println("QUIT");

   String response;
   while ((response = in.readLine()) != null) {
    if (response.startsWith("BYE|")) {
     System.out.println("\n" + response.substring(4));
     break;
    }
   }

  } catch (IOException e) {
   // Ignorer les erreurs lors de la fermeture
  } finally {
   disconnect();
  }
 }

 /**
  * Ferme la connexion.
  */
 public void disconnect() {
  try {
   if (in != null)
    in.close();
   if (out != null)
    out.close();
   if (socket != null && !socket.isClosed()) {
    socket.close();
   }
   connected = false;
   System.out.println("Déconnecté.");
  } catch (IOException e) {
   // Ignorer
  }
 }

 /**
  * Lit un entier de l'utilisateur avec validation.
  * 
  * @param prompt Le message à afficher
  * @param min    La valeur minimale acceptée
  * @param max    La valeur maximale acceptée
  * @return L'entier saisi par l'utilisateur
  */
 private int readIntInput(String prompt, int min, int max) {
  while (true) {
   System.out.print(prompt);
   String input = scanner.nextLine().trim();

   try {
    int value = Integer.parseInt(input);
    if (value >= min && value <= max) {
     return value;
    } else {
     System.out.println("Veuillez entrer un nombre entre " + min + " et " + max + ".");
    }
   } catch (NumberFormatException e) {
    System.out.println("Entrée invalide. Veuillez entrer un nombre.");
   }
  }
 }

 /**
  * Point d'entrée principal du client.
  */
 public static void main(String[] args) {
  System.out.println("╔═══════════════════════════════════════════════════════╗");
  System.out.println("║            🎱 CLIENT BINGO 🎱                         ║");
  System.out.println("╚═══════════════════════════════════════════════════════╝");
  System.out.println();

  BingoClient client = new BingoClient();

  if (client.connect()) {
   client.startInteractiveMode();
  } else {
   System.err.println("\nImpossible de se connecter au serveur.");
   System.err.println("Vérifiez que:");
   System.err.println("  1. Le serveur RMI est démarré (ServerRmi)");
   System.err.println("  2. La Gateway est démarrée (GatewayServer)");
  }
 }
}
