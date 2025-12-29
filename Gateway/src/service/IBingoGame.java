package service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interface distante pour le jeu Bingo.
 * Copie de l'interface côté serveur pour la communication RMI.
 */
public interface IBingoGame extends Remote {

 String startGame(String playerName) throws RemoteException;

 String makeGuess(String sessionId, int prediction) throws RemoteException;

 int getCurrentScore(String sessionId) throws RemoteException;

 int getRemainingAttempts(String sessionId) throws RemoteException;

 boolean isGameOver(String sessionId) throws RemoteException;

 String getBestScore() throws RemoteException;

 List<String> getTopScores() throws RemoteException;

 String endGame(String sessionId) throws RemoteException;
}
