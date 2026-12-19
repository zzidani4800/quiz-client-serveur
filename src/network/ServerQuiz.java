package network;

import model.Question;
import model.DonneesQuiz;
import model.Quiz;
import model.Score;
import rmi.GestionQuizImpl;
import storage.StockageDonnees;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Serveur socket qui crée un thread pour chaque client connecté. */
public class ServerQuiz {
    private static final String FICHIER_DONNEES = "quiz-data.ser";

    private final int port;
    private final List<Quiz> quizDisponibles;
    private final List<Score> scores;

    public ServerQuiz(int port, List<Quiz> quizDisponibles, List<Score> scores,
                      String fichierDonnees) {
        this.port = port;
        this.quizDisponibles = quizDisponibles;
        this.scores = scores;
        this.fichierDonnees = fichierDonnees;
    }

    private final String fichierDonnees;

    /** Accepte les clients en continu et délègue chacun à un thread séparé. */
    public void demarrer() throws IOException {
        try (ServerSocket serveur = new ServerSocket(port)) {
            System.out.println("Serveur démarré sur le port " + port + ". En attente d'un client...");

            int numeroClient = 1;
            while (true) {
                Socket socket = serveur.accept();
                System.out.println("Client connecté : " + socket.getInetAddress());

                // Chaque client est traité indépendamment des autres.
                Thread threadClient = new Thread(
                    new ClientHandler(socket, quizDisponibles, scores, fichierDonnees),
                        "ClientQuiz-" + numeroClient
                );
                threadClient.start();
                numeroClient++;
            }
        }
    }

    /** Charge les données, démarre RMI et le serveur socket. */
    public static void main(String[] args) {
        DonneesQuiz donnees = null;
        try {
            donnees = StockageDonnees.charger(FICHIER_DONNEES);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Impossible de lire les données sauvegardées : " + e.getMessage());
        }

        List<Quiz> quiz = Collections.synchronizedList(new ArrayList<Quiz>());
        List<Score> scores = Collections.synchronizedList(new ArrayList<Score>());
        if (donnees != null) {
            quiz.addAll(donnees.getQuiz());
            scores.addAll(donnees.getScores());
            System.out.println("Données chargées depuis " + FICHIER_DONNEES + ".");
        } else {
            // Premier démarrage : ajoute un quiz pour pouvoir tester l'application.
            Quiz quizJava = new Quiz("Découverte de Java");
            quizJava.ajouterQuestion(new Question(
                    "Quel mot-clé déclare une classe en Java ?",
                    Arrays.asList("class", "function", "define", "struct"),
                    0
            ));
            quiz.add(quizJava);
        }

        ServerQuiz serveur = new ServerQuiz(5000, quiz, scores, FICHIER_DONNEES);
        // À l'arrêt (par exemple avec Ctrl+C), les quiz et les scores sont enregistrés.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                StockageDonnees.sauvegarder(FICHIER_DONNEES, quiz, scores);
                System.out.println("Données sauvegardées dans " + FICHIER_DONNEES + ".");
            } catch (IOException e) {
                System.out.println("Erreur pendant la sauvegarde : " + e.getMessage());
            }
        }, "SauvegardeQuiz"));

        try {
            // Le registre RMI permet à l'interface du professeur de trouver le service.
            LocateRegistry.createRegistry(1099);
                Naming.rebind("rmi://localhost/GestionQuiz",
                    new GestionQuizImpl(quiz, scores, FICHIER_DONNEES));
            System.out.println("Service RMI prêt sur le port 1099.");

            serveur.demarrer();
        } catch (IOException e) {
            System.out.println("Erreur du serveur ou du service RMI : " + e.getMessage());
        }
    }
}
