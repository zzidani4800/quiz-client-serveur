package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Représente un quiz contenant un titre et des questions. */
public class Quiz implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String titre;
    private final List<Question> questions;

    public Quiz(String titre) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre du quiz ne peut pas être vide.");
        }

        this.titre = titre;
        this.questions = new ArrayList<Question>();
    }

    public String getTitre() {
        return titre;
    }

    /** Ajoute une question à la fin du quiz. */
    public void ajouterQuestion(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("La question ne peut pas être nulle.");
        }
        questions.add(question);
    }

    /** Supprime la question située à l'index indiqué, en commençant à 0. */
    public void supprimerQuestion(int index) {
        if (index < 0 || index >= questions.size()) {
            throw new IndexOutOfBoundsException("Aucune question à cet index.");
        }
        questions.remove(index);
    }

    /** Retourne une copie de la liste des questions. */
    public List<Question> getQuestions() {
        return new ArrayList<Question>(questions);
    }
}
