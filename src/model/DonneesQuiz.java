package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Contient toutes les données persistantes du serveur. */
public class DonneesQuiz implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Quiz> quiz;
    private final List<Score> scores;

    public DonneesQuiz(List<Quiz> quiz, List<Score> scores) {
        this.quiz = new ArrayList<Quiz>(quiz);
        this.scores = new ArrayList<Score>(scores);
    }

    public List<Quiz> getQuiz() {
        return new ArrayList<Quiz>(quiz);
    }

    public List<Score> getScores() {
        return new ArrayList<Score>(scores);
    }
}
