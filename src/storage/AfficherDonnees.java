package storage;

import model.DonneesQuiz;
import model.Question;
import model.Quiz;
import model.Score;

import java.io.IOException;
import java.util.List;

/** Affiche dans la console le contenu lisible du fichier quiz-data.ser. */
public class AfficherDonnees {
    public static void main(String[] args) {
        try {
            DonneesQuiz donnees = StockageDonnees.charger("quiz-data.ser");
            if (donnees == null) {
                System.out.println("Le fichier quiz-data.ser n'existe pas encore.");
                return;
            }

            List<Quiz> quiz = donnees.getQuiz();
            System.out.println("=== QUIZ ===");
            for (Quiz unQuiz : quiz) {
                System.out.println("\nQuiz : " + unQuiz.getTitre());
                List<Question> questions = unQuiz.getQuestions();
                for (int i = 0; i < questions.size(); i++) {
                    Question question = questions.get(i);
                    System.out.println("  Question " + (i + 1) + " : " + question.getEnonce());
                    List<String> reponses = question.getReponses();
                    for (int j = 0; j < reponses.size(); j++) {
                        String marqueur = j == question.getIndexBonneReponse() ? " (bonne réponse)" : "";
                        System.out.println("    " + (j + 1) + ". " + reponses.get(j) + marqueur);
                    }
                }
            }

            System.out.println("\n=== CLASSEMENT / SCORES ===");
            List<Score> scores = donnees.getScores();
            if (scores.isEmpty()) {
                System.out.println("Aucun score enregistré.");
            }
            for (Score score : scores) {
                System.out.println(score.getNomJoueur() + " | " + score.getTitreQuiz()
                        + " | " + score.getPoints() + " point(s)");
            }
        } catch (IOException e) {
            System.out.println("Erreur de lecture du fichier : " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Une classe enregistrée est introuvable : " + e.getMessage());
        }
    }
}
