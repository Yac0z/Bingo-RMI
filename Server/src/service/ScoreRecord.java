package service;

import java.io.Serializable;

/**
 * Classe représentant un score enregistré.
 * Utilisée pour stocker et comparer les scores des joueurs.
 */
public class ScoreRecord implements Serializable, Comparable<ScoreRecord> {
 private static final long serialVersionUID = 1L;

 private String playerName;
 private int score;
 private long timestamp;

 /**
  * Constructeur de ScoreRecord.
  * 
  * @param playerName Le nom du joueur
  * @param score      Le score obtenu
  */
 public ScoreRecord(String playerName, int score) {
  this.playerName = playerName;
  this.score = score;
  this.timestamp = System.currentTimeMillis();
 }

 // Getters
 public String getPlayerName() {
  return playerName;
 }

 public int getScore() {
  return score;
 }

 public long getTimestamp() {
  return timestamp;
 }

 @Override
 public int compareTo(ScoreRecord other) {
  // Trier par score décroissant
  return Integer.compare(other.score, this.score);
 }

 @Override
 public String toString() {
  return playerName + " : " + score + "/10";
 }
}
