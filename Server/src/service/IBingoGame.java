package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interface distante pour le jeu Bingo.
 * Cette interface définit les méthodes accessibles via RMI.
 */
public interface IBingoGame extends Remote {

 /**
  * Démarre une nouvelle partie de Bingo pour un joueur.
  * 
  * @param playerName Le nom du joueur
  * @return L'identifiant de session du joueur
  * @throws RemoteException En cas d'erreur de communication
  */
 String startGame(String playerName) throws RemoteException;

 /**
  * Permet au joueur de faire une prédiction.
  * 
  * @param sessionId  L'identifiant de session du joueur
  * @param prediction Le numéro prédit (0-9)
  * @return Le résultat du tirage avec indication si la prédiction est correcte
  * @throws RemoteException En cas d'erreur de communication
  */
 String makeGuess(String sessionId, int prediction) throws RemoteException;

 /**
  * Récupère le score actuel du joueur.
  * 
  * @param sessionId L'identifiant de session du joueur
  * @return Le score actuel
  * @throws RemoteException En cas d'erreur de communication
  */
 int getCurrentScore(String sessionId) throws RemoteException;

 /**
  * Récupère le nombre de tentatives restantes.
  * 
  * @param sessionId L'identifiant de session du joueur
  * @return Le nombre de tentatives restantes
  * @throws RemoteException En cas d'erreur de communication
  */
 int getRemainingAttempts(String sessionId) throws RemoteException;

 /**
  * Vérifie si la partie est terminée.
  * 
  * @param sessionId L'identifiant de session du joueur
  * @return true si la partie est terminée, false sinon
  * @throws RemoteException En cas d'erreur de communication
  */
 boolean isGameOver(String sessionId) throws RemoteException;

 /**
  * Récupère le meilleur score enregistré.
  * 
  * @return Le meilleur score et le nom du joueur
  * @throws RemoteException En cas d'erreur de communication
  */
 String getBestScore() throws RemoteException;

 /**
  * Récupère la liste des meilleurs scores.
  * 
  * @return Liste des meilleurs scores
  * @throws RemoteException En cas d'erreur de communication
  */
 List<String> getTopScores() throws RemoteException;

 /**
  * Termine la session du joueur.
  * 
  * @param sessionId L'identifiant de session du joueur
  * @return Le résultat final de la partie
  * @throws RemoteException En cas d'erreur de communication
  */
 String endGame(String sessionId) throws RemoteException;
}
