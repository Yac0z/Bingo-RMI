package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe représentant une session de jeu Bingo pour un joueur.
 * Gère l'état du jeu incluant l'urne, le score et les tentatives.
 */
public class GameSession {
 private String sessionId;
 private String playerName;
 private int score;
 private int attempts;
 private static final int MAX_ATTEMPTS = 10;
 private List<Integer> urne; // Urne contenant les boules (tirage sans remise)
 private List<Integer> drawnNumbers; // Numéros déjà tirés

 /**
  * Constructeur de GameSession.
  * 
  * @param sessionId  L'identifiant unique de la session
  * @param playerName Le nom du joueur
  */
 public GameSession(String sessionId, String playerName) {
  this.sessionId = sessionId;
  this.playerName = playerName;
  this.score = 0;
  this.attempts = 0;
  this.drawnNumbers = new ArrayList<>();
  initializeUrne();
 }

 /**
  * Initialise l'urne avec les boules numérotées de 0 à 9.
  */
 private void initializeUrne() {
  urne = new ArrayList<>();
  for (int i = 0; i <= 9; i++) {
   urne.add(i);
  }
  // Mélanger l'urne pour un tirage aléatoire
  Collections.shuffle(urne);
 }

 /**
  * Effectue un tirage de l'urne (sans remise).
  * 
  * @return Le numéro tiré, ou -1 si l'urne est vide
  */
 public int drawNumber() {
  if (urne.isEmpty()) {
   return -1;
  }
  int drawnNumber = urne.remove(0);
  drawnNumbers.add(drawnNumber);
  return drawnNumber;
 }

 /**
  * Vérifie si la prédiction est correcte et met à jour le score.
  * 
  * @param prediction  La prédiction du joueur
  * @param drawnNumber Le numéro tiré
  * @return true si la prédiction est correcte
  */
 public boolean checkPrediction(int prediction, int drawnNumber) {
  attempts++;
  if (prediction == drawnNumber) {
   score++;
   return true;
  }
  return false;
 }

 /**
  * Vérifie si la partie est terminée.
  * 
  * @return true si toutes les tentatives sont épuisées ou l'urne est vide
  */
 public boolean isGameOver() {
  return attempts >= MAX_ATTEMPTS || urne.isEmpty();
 }

 // Getters
 public String getSessionId() {
  return sessionId;
 }

 public String getPlayerName() {
  return playerName;
 }

 public int getScore() {
  return score;
 }

 public int getAttempts() {
  return attempts;
 }

 public int getRemainingAttempts() {
  return MAX_ATTEMPTS - attempts;
 }

 public List<Integer> getDrawnNumbers() {
  return new ArrayList<>(drawnNumbers);
 }

 public int getMaxAttempts() {
  return MAX_ATTEMPTS;
 }
}
