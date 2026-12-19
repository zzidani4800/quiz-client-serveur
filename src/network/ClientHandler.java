package network;

import model.Quiz;
import model.Question;
import model.Score;
import storage.StockageDonnees;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/** Traite la connexion d'un client dans son propre thread. */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final List<Quiz> quizDisponibles;
    private final List<Score> scores;
    private final String fichierDonnees;

    public ClientHandler(Socket socket, List<Quiz> quizDisponibles, List<Score> scores,
                         String fichierDonnees) {
        this.socket = socket;
        // On garde la liste partagée pour sauvegarder aussi les changements RMI du professeur.
        this.quizDisponibles = quizDisponibles;
        this.scores = scores;
        this.fichierDonnees = fichierDonnees;
    }

    @Override
    public void run() {
        try (Socket connexion = socket;
             ObjectOutputStream sortie = new ObjectOutputStream(connexion.getOutputStream())) {
            // Le client crée aussi son ObjectOutputStream en premier : cela évite un blocage.
            sortie.flush();
            try (ObjectInputStream entree = new ObjectInputStream(connexion.getInputStream())) {
                String nomJoueur = entree.readUTF();
                List<Quiz> quizPourClient;
                synchronized (quizDisponibles) {
                    quizPourClient = new ArrayList<Quiz>(quizDisponibles);
                }

                // Le serveur envoie la liste afin que le client choisisse un quiz.
                sortie.writeObject(quizPourClient);
                sortie.flush();

                int indexQuiz = entree.readInt();
                if (indexQuiz < 0 || indexQuiz >= quizPourClient.size()) {
                    envoyerErreur(sortie, "Le quiz choisi n'existe pas.");
                    return;
                }

                Quiz quizChoisi = quizPourClient.get(indexQuiz);
                if (quizChoisi.getQuestions().isEmpty()) {
                    envoyerErreur(sortie, "Ce quiz ne contient aucune question.");
                    return;
                }

                sortie.writeBoolean(true);
                sortie.writeObject(quizChoisi);
                sortie.flush();

                int points = 0;
                for (Question question : quizChoisi.getQuestions()) {
                    int reponse = entree.readInt();
                    if (reponse == question.getIndexBonneReponse()) {
                        points++;
                    }
                }

                // Le score est calculé par le serveur, pas par le client.
                Score score = new Score(nomJoueur, quizChoisi.getTitre(), points);
                synchronized (scores) {
                    scores.add(score);
                }
                try {
                    StockageDonnees.sauvegarder(fichierDonnees, quizDisponibles, scores);
                } catch (IOException e) {
                    System.out.println("Erreur pendant la sauvegarde du score : " + e.getMessage());
                }
                sortie.writeObject(score);
                sortie.flush();
                System.out.println("Quiz terminé pour " + nomJoueur + " : " + points + " point(s).");
            }
        } catch (IOException e) {
            System.out.println("Erreur avec un client : " + e.getMessage());
        }
    }

    /** Informe le client qu'il ne peut pas commencer le quiz demandé. */
    private void envoyerErreur(ObjectOutputStream sortie, String message) throws IOException {
        sortie.writeBoolean(false);
        sortie.writeUTF(message);
        sortie.flush();
    }
}
