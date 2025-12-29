package service;

import java.io.*;
import java.net.*;
import java.rmi.Naming;
import java.util.List;

/**
 * Classe qui gère la communication avec un client spécifique.
 * Cette classe utilise le multithreading pour gérer plusieurs clients
 * simultanément.
 */
public class ClientHandler implements Runnable {

 private Socket clientSocket;
 private IBingoGame bingoService;
 private BufferedReader in;
 private PrintWriter out;
 private String clientId;
 private static int clientCounter = 0;

 /**
  * Constructeur de ClientHandler.
  * 
  * @param clientSocket Le socket de communication avec le client
  * @param bingoService La référence au service RMI Bingo
  */
 public ClientHandler(Socket clientSocket, IBingoGame bingoService) {
  this.clientSocket = clientSocket;
  this.bingoService = bingoService;
  this.clientId = "Client_" + (++clientCounter);
 }

 @Override
 public void run() {
  try {
   // Initialiser les flux d'entrée/sortie
   in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
   out = new PrintWriter(clientSocket.getOutputStream(), true);

   System.out.println("[GATEWAY] " + clientId + " connecté depuis: " +
     clientSocket.getInetAddress().getHostAddress());

   // Envoyer un message de bienvenue
   sendWelcomeMessage();

   String inputLine;
   String sessionId = null;

   // Boucle principale de communication
   while ((inputLine = in.readLine()) != null) {
    System.out.println("[GATEWAY] " + clientId + " - Commande reçue: " + inputLine);

    String[] parts = inputLine.split("\\|");
    String command = parts[0].toUpperCase();

    try {
     switch (command) {
      case "START":
       if (parts.length > 1) {
        String playerName = parts[1];
        sessionId = bingoService.startGame(playerName);
        out.println("SESSION|" + sessionId);
        out.println("INFO|Partie démarrée! Bonne chance, " + playerName + "!");
       } else {
        out.println("ERROR|Nom du joueur requis");
       }
       break;

      case "GUESS":
       if (sessionId != null && parts.length > 1) {
        int prediction = Integer.parseInt(parts[1]);
        String result = bingoService.makeGuess(sessionId, prediction);
        // Encoder les retours à la ligne pour la transmission
        String encodedResult = result.replace("\n", "<<NL>>");
        out.println("RESULT|" + encodedResult);

        // Vérifier si la partie est terminée et envoyer immédiatement
        if (bingoService.isGameOver(sessionId)) {
         out.println("GAMEOVER|La partie est terminée!");
        } else {
         out.println("END_TURN");
        }
       } else {
        out.println("ERROR|Session non initialisée ou prédiction manquante");
       }
       break;

      case "SCORE":
       if (sessionId != null) {
        int score = bingoService.getCurrentScore(sessionId);
        int remaining = bingoService.getRemainingAttempts(sessionId);
        out.println("SCORE|Score actuel: " + score + " | Tentatives restantes: " + remaining);
       } else {
        out.println("ERROR|Session non initialisée");
       }
       break;

      case "BESTSCORE":
       String bestScore = bingoService.getBestScore();
       out.println("BESTSCORE|" + bestScore);
       break;

      case "TOPSCORES":
       List<String> topScores = bingoService.getTopScores();
       for (String scoreLine : topScores) {
        out.println("TOPSCORES|" + scoreLine);
       }
       out.println("END_TOPSCORES");
       break;

      case "END":
       if (sessionId != null) {
        String finalResult = bingoService.endGame(sessionId);
        // Encoder les retours à la ligne pour la transmission
        String encodedFinal = finalResult.replace("\n", "<<NL>>");
        out.println("FINAL|" + encodedFinal);
        sessionId = null;
       } else {
        out.println("ERROR|Aucune partie en cours");
       }
       break;

      case "QUIT":
       if (sessionId != null) {
        bingoService.endGame(sessionId);
       }
       out.println("BYE|Merci d'avoir joué! À bientôt!");
       return; // Sortir de la boucle et fermer la connexion

      case "HELP":
       sendHelpMessage();
       break;

      default:
       out.println("ERROR|Commande inconnue: " + command);
       break;
     }
    } catch (NumberFormatException e) {
     out.println("ERROR|Format de nombre invalide");
    } catch (Exception e) {
     out.println("ERROR|" + e.getMessage());
    }
   }

  } catch (IOException e) {
   System.err.println("[GATEWAY] Erreur de communication avec " + clientId + ": " + e.getMessage());
  } finally {
   closeConnection();
  }
 }

 /**
  * Envoie le message de bienvenue au client.
  */
 private void sendWelcomeMessage() {
  out.println("WELCOME|╔═══════════════════════════════════════════════════╗");
  out.println("WELCOME|║         🎱 BIENVENUE AU JEU BINGO! 🎱             ║");
  out.println("WELCOME|╠═══════════════════════════════════════════════════╣");
  out.println("WELCOME|║  Prédisez les numéros de 0 à 9!                   ║");
  out.println("WELCOME|║  10 tentatives par partie.                        ║");
  out.println("WELCOME|║  Tapez HELP pour voir les commandes.              ║");
  out.println("WELCOME|╚═══════════════════════════════════════════════════╝");
  out.println("END_WELCOME");
 }

 /**
  * Envoie le message d'aide au client.
  */
 private void sendHelpMessage() {
  out.println("HELP|═══════════════════════════════════════════════════");
  out.println("HELP|                  COMMANDES DISPONIBLES            ");
  out.println("HELP|═══════════════════════════════════════════════════");
  out.println("HELP| START|<nom>     - Démarrer une nouvelle partie    ");
  out.println("HELP| GUESS|<0-9>     - Faire une prédiction            ");
  out.println("HELP| SCORE           - Voir votre score actuel         ");
  out.println("HELP| BESTSCORE       - Voir le meilleur score          ");
  out.println("HELP| TOPSCORES       - Voir le tableau des scores      ");
  out.println("HELP| END             - Terminer la partie en cours     ");
  out.println("HELP| QUIT            - Quitter le jeu                  ");
  out.println("HELP| HELP            - Afficher cette aide             ");
  out.println("HELP|═══════════════════════════════════════════════════");
  out.println("END_HELP");
 }

 /**
  * Ferme la connexion avec le client.
  */
 private void closeConnection() {
  try {
   if (in != null)
    in.close();
   if (out != null)
    out.close();
   if (clientSocket != null && !clientSocket.isClosed()) {
    clientSocket.close();
   }
   System.out.println("[GATEWAY] " + clientId + " déconnecté.");
  } catch (IOException e) {
   System.err.println("[GATEWAY] Erreur lors de la fermeture de la connexion: " + e.getMessage());
  }
 }
}
