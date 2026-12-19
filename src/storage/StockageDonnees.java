package storage;

import model.DonneesQuiz;
import model.Quiz;
import model.Score;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

/** Charge et enregistre les quiz et les scores par sérialisation Java. */
public final class StockageDonnees {
    private StockageDonnees() {
        // Cette classe ne contient que des méthodes statiques.
    }

    /** Lit les données du fichier ; retourne null si le fichier n'existe pas encore. */
    public static DonneesQuiz charger(String cheminFichier) throws IOException, ClassNotFoundException {
        try (ObjectInputStream entree = new ObjectInputStream(new FileInputStream(cheminFichier))) {
            Object objet = entree.readObject();
            if (!(objet instanceof DonneesQuiz)) {
                throw new IOException("Le fichier ne contient pas les données attendues.");
            }
            return (DonneesQuiz) objet;
        } catch (java.io.FileNotFoundException e) {
            return null;
        }
    }

    /** Écrit une copie des données actuelles dans le fichier. */
    public static void sauvegarder(String cheminFichier, List<Quiz> quiz,
                                   List<Score> scores) throws IOException {
        DonneesQuiz donnees;
        synchronized (quiz) {
            synchronized (scores) {
                donnees = new DonneesQuiz(quiz, scores);
            }
        }

        try (ObjectOutputStream sortie = new ObjectOutputStream(
                new FileOutputStream(cheminFichier))) {
            sortie.writeObject(donnees);
            sortie.flush();
        }
    }
}
