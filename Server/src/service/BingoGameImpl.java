package service;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implémentation du serveur de jeu Bingo.
 * Cette classe gère la logique métier du jeu et les sessions des joueurs.
 */
public class BingoGameImpl extends UnicastRemoteObject implements IBingoGame {
 private static final long serialVersionUID = 1L;

 // Map des sessions actives (thread-safe)
 private Map<String, GameSession> activeSessions;

 // Liste des meilleurs scores
 private List<ScoreRecord> scoreBoard;

 // Compteur pour générer des IDs de session uniques
 private int sessionCounter;

 /**
  * Constructeur de BingoGameImpl.
  * 
  * @throws RemoteException En cas d'erreur lors de l'export de l'objet distant
  */
 public BingoGameImpl() throws RemoteException {
  super();
  this.activeSessions = new ConcurrentHashMap<>();
  this.scoreBoard = Collections.synchronizedList(new ArrayList<>());
  this.sessionCounter = 0;
 }

 @Override
 public synchronized String startGame(String playerName) throws RemoteException {
  sessionCounter++;
  String sessionId = "SESSION_" + sessionCounter + "_" + System.currentTimeMillis();
  GameSession session = new GameSession(sessionId, playerName);
  activeSessions.put(sessionId, session);

  System.out.println("[SERVEUR] Nouvelle partie démarrée pour: " + playerName + " (Session: " + sessionId + ")");

  return sessionId;
 }

 @Override
 public String makeGuess(String sessionId, int prediction) throws RemoteException {
  GameSession session = activeSessions.get(sessionId);

  if (session == null) {
   return "Erreur: Session invalide ou expirée.";
  }

  if (session.isGameOver()) {
   return "La partie est terminée. Score final: " + session.getScore() + "/" + session.getMaxAttempts();
  }

  if (prediction < 0 || prediction > 9) {
   return "Erreur: La prédiction doit être entre 0 et 9.";
  }

  // Tirage d'un numéro de l'urne
  int drawnNumber = session.drawNumber();

  if (drawnNumber == -1) {
   return "L'urne est vide. Partie terminée.";
  }

  // Vérification de la prédiction
  boolean correct = session.checkPrediction(prediction, drawnNumber);

  StringBuilder result = new StringBuilder();
  result.append("┌─────────────────────────────────────┐\n");
  result.append("│ Tentative ").append(session.getAttempts()).append("/").append(session.getMaxAttempts()).append("\n");
  result.append("│ Votre prédiction: ").append(prediction).append("\n");
  result.append("│ Numéro tiré: ").append(drawnNumber).append("\n");
  result.append("│ Résultat: ").append(correct ? "✓ CORRECT!" : "✗ Incorrect").append("\n");
  result.append("│ Score actuel: ").append(session.getScore()).append("/").append(session.getAttempts()).append("\n");
  result.append("│ Tentatives restantes: ").append(session.getRemainingAttempts()).append("\n");
  result.append("└─────────────────────────────────────┘");

  System.out.println("[SERVEUR] " + session.getPlayerName() + " - Prédiction: " + prediction +
    ", Tiré: " + drawnNumber + ", " + (correct ? "Correct" : "Incorrect"));

  return result.toString();
 }

 @Override
 public int getCurrentScore(String sessionId) throws RemoteException {
  GameSession session = activeSessions.get(sessionId);
  if (session == null) {
   return -1;
  }
  return session.getScore();
 }

 @Override
 public int getRemainingAttempts(String sessionId) throws RemoteException {
  GameSession session = activeSessions.get(sessionId);
  if (session == null) {
   return -1;
  }
  return session.getRemainingAttempts();
 }

 @Override
 public boolean isGameOver(String sessionId) throws RemoteException {
  GameSession session = activeSessions.get(sessionId);
  if (session == null) {
   return true;
  }
  return session.isGameOver();
 }

 @Override
 public String getBestScore() throws RemoteException {
  if (scoreBoard.isEmpty()) {
   return "Aucun score enregistré pour le moment.";
  }

  // Trier et récupérer le meilleur score
  Collections.sort(scoreBoard);
  ScoreRecord best = scoreBoard.get(0);

  return "🏆 Meilleur score: " + best.toString();
 }

 @Override
 public List<String> getTopScores() throws RemoteException {
  List<String> topScores = new ArrayList<>();

  if (scoreBoard.isEmpty()) {
   topScores.add("Aucun score enregistré.");
   return topScores;
  }

  // Trier les scores
  Collections.sort(scoreBoard);

  // Retourner les 10 meilleurs scores
  int count = Math.min(10, scoreBoard.size());
  topScores.add("═══════════════════════════════════");
  topScores.add("       🏆 TABLEAU DES SCORES 🏆     ");
  topScores.add("═══════════════════════════════════");

  for (int i = 0; i < count; i++) {
   String medal = "";
   switch (i) {
    case 0:
     medal = "🥇 ";
     break;
    case 1:
     medal = "🥈 ";
     break;
    case 2:
     medal = "🥉 ";
     break;
    default:
     medal = (i + 1) + ". ";
     break;
   }
   topScores.add(medal + scoreBoard.get(i).toString());
  }

  topScores.add("═══════════════════════════════════");

  return topScores;
 }

 @Override
 public String endGame(String sessionId) throws RemoteException {
  GameSession session = activeSessions.get(sessionId);

  if (session == null) {
   return "Erreur: Session invalide ou déjà terminée.";
  }

  // Enregistrer le score
  ScoreRecord record = new ScoreRecord(session.getPlayerName(), session.getScore());
  scoreBoard.add(record);

  StringBuilder result = new StringBuilder();
  result.append("\n╔═══════════════════════════════════════╗\n");
  result.append("║         🎯 PARTIE TERMINÉE 🎯         ║\n");
  result.append("╠═══════════════════════════════════════╣\n");
  result.append("║ Joueur: ").append(String.format("%-28s", session.getPlayerName())).append("║\n");
  result.append("║ Score final: ").append(String.format("%-23s", session.getScore() + "/" + session.getMaxAttempts()))
    .append("║\n");
  result.append("║ Numéros tirés: ").append(String.format("%-21s", session.getDrawnNumbers().toString())).append("║\n");
  result.append("╚═══════════════════════════════════════╝\n");

  // Supprimer la session
  activeSessions.remove(sessionId);

  System.out.println("[SERVEUR] Partie terminée pour: " + session.getPlayerName() +
    " - Score: " + session.getScore() + "/" + session.getMaxAttempts());

  return result.toString();
 }
}
