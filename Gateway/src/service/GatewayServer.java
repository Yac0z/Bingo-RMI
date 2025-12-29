package service;

import java.io.*;
import java.net.*;
import java.rmi.Naming;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Classe principale de la Gateway (Middleware).
 * Cette couche gère les connexions des clients via TCP/IP
 * et communique avec le serveur RMI pour la logique métier.
 * Supporte plusieurs clients simultanément grâce au multithreading.
 */
public class GatewayServer {

 private static final int GATEWAY_PORT = 5000;
 private static final String RMI_URL = "rmi://localhost:1099/BingoGame";
 private static final int MAX_THREADS = 10; // Nombre maximum de clients simultanés

 private ServerSocket serverSocket;
 private IBingoGame bingoService;
 private ExecutorService threadPool;
 private boolean running;

 /**
  * Constructeur de GatewayServer.
  */
 public GatewayServer() {
  this.threadPool = Executors.newFixedThreadPool(MAX_THREADS);
  this.running = false;
 }

 /**
  * Démarre le serveur Gateway.
  */
 public void start() {
  try {
   // Connexion au service RMI
   System.out.println("╔═══════════════════════════════════════════════════════╗");
   System.out.println("║        GATEWAY BINGO - Démarrage en cours...          ║");
   System.out.println("╚═══════════════════════════════════════════════════════╝");

   System.out.println("[INFO] Connexion au serveur RMI...");
   bingoService = (IBingoGame) Naming.lookup(RMI_URL);
   System.out.println("[INFO] ✓ Connecté au service RMI: " + RMI_URL);

   // Démarrer le serveur TCP
   serverSocket = new ServerSocket(GATEWAY_PORT);
   running = true;

   System.out.println("[INFO] ✓ Serveur Gateway démarré sur le port " + GATEWAY_PORT);
   System.out.println("[INFO] Capacité maximale: " + MAX_THREADS + " clients simultanés");
   System.out.println();
   System.out.println("╔═══════════════════════════════════════════════════════╗");
   System.out.println("║          ✓ GATEWAY PRÊTE                              ║");
   System.out.println("║          En attente de connexions clients...          ║");
   System.out.println("╚═══════════════════════════════════════════════════════╝");
   System.out.println();

   // Accepter les connexions clients
   while (running) {
    try {
     Socket clientSocket = serverSocket.accept();
     System.out.println("[GATEWAY] Nouvelle connexion acceptée de: " +
       clientSocket.getInetAddress().getHostAddress());

     // Créer un nouveau handler pour ce client et l'exécuter dans un thread
     ClientHandler handler = new ClientHandler(clientSocket, bingoService);
     threadPool.execute(handler);

    } catch (SocketException e) {
     if (running) {
      System.err.println("[GATEWAY] Erreur de socket: " + e.getMessage());
     }
    }
   }

  } catch (Exception e) {
   System.err.println("[ERREUR] Échec du démarrage de la Gateway:");
   e.printStackTrace();
  } finally {
   stop();
  }
 }

 /**
  * Arrête le serveur Gateway.
  */
 public void stop() {
  running = false;
  try {
   if (serverSocket != null && !serverSocket.isClosed()) {
    serverSocket.close();
   }
   if (threadPool != null) {
    threadPool.shutdown();
   }
   System.out.println("[INFO] Gateway arrêtée.");
  } catch (IOException e) {
   System.err.println("[ERREUR] Erreur lors de l'arrêt de la Gateway: " + e.getMessage());
  }
 }

 /**
  * Point d'entrée principal de la Gateway.
  */
 public static void main(String[] args) {
  GatewayServer gateway = new GatewayServer();

  // Ajouter un hook pour arrêter proprement le serveur
  Runtime.getRuntime().addShutdownHook(new Thread(() -> {
   System.out.println("\n[INFO] Arrêt de la Gateway...");
   gateway.stop();
  }));

  gateway.start();
 }
}
