package model;

import java.io.Serializable;

/** Représente le résultat d'un joueur pour un quiz. */
public class Score implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nomJoueur;
    private final String titreQuiz;
    private final int points;

    public Score(String nomJoueur, String titreQuiz, int points) {
        if (nomJoueur == null || nomJoueur.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du joueur ne peut pas être vide.");
        }
        if (titreQuiz == null || titreQuiz.trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre du quiz ne peut pas être vide.");
        }
        if (points < 0) {
            throw new IllegalArgumentException("Le score ne peut pas être négatif.");
        }

        this.nomJoueur = nomJoueur;
        this.titreQuiz = titreQuiz;
        this.points = points;
    }

    public String getNomJoueur() {
        return nomJoueur;
    }

    public String getTitreQuiz() {
        return titreQuiz;
    }

    public int getPoints() {
        return points;
    }
}
