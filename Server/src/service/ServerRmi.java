package service;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Classe principale du serveur RMI pour le jeu Bingo.
 * Ce serveur expose l'objet BingoGame pour les clients distants.
 */
public class ServerRmi {

 private static final int RMI_PORT = 1099;
 private static final String SERVICE_NAME = "BingoGame";

 public static void main(String[] args) {
  try {
   System.out.println("╔═══════════════════════════════════════════════════════╗");
   System.out.println("║        SERVEUR BINGO - Démarrage en cours...          ║");
   System.out.println("╚═══════════════════════════════════════════════════════╝");

   // Créer le registre RMI sur le port spécifié
   LocateRegistry.createRegistry(RMI_PORT);
   System.out.println("[INFO] Registre RMI créé sur le port " + RMI_PORT);

   // Créer l'instance du jeu Bingo
   BingoGameImpl bingoGame = new BingoGameImpl();
   System.out.println("[INFO] Instance BingoGame créée: " + bingoGame.toString());

   // Enregistrer l'objet distant dans le registre RMI
   String rmiUrl = "rmi://localhost:" + RMI_PORT + "/" + SERVICE_NAME;
   Naming.rebind(rmiUrl, bingoGame);

   System.out.println("[INFO] Service publié sous le nom: " + SERVICE_NAME);
   System.out.println("[INFO] URL RMI: " + rmiUrl);
   System.out.println();
   System.out.println("╔═══════════════════════════════════════════════════════╗");
   System.out.println("║          ✓ SERVEUR BINGO PRÊT                         ║");
   System.out.println("║          En attente de connexions clients...          ║");
   System.out.println("╚═══════════════════════════════════════════════════════╝");

  } catch (Exception e) {
   System.err.println("[ERREUR] Échec du démarrage du serveur:");
   e.printStackTrace();
  }
 }
}
