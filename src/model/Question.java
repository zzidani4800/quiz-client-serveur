package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Représente une question avec quatre réponses possibles. */
public class Question implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String enonce;
    private final List<String> reponses;
    private final int indexBonneReponse;

    /**
     * Crée une question.
     * L'index de la bonne réponse commence à 0.
     */
    public Question(String enonce, List<String> reponses, int indexBonneReponse) {
        if (enonce == null || enonce.trim().isEmpty()) {
            throw new IllegalArgumentException("L'énoncé ne peut pas être vide.");
        }
        if (reponses == null || reponses.size() != 4) {
            throw new IllegalArgumentException("Une question doit avoir exactement quatre réponses.");
        }
        if (indexBonneReponse < 0 || indexBonneReponse >= 4) {
            throw new IllegalArgumentException("L'index de la bonne réponse doit être compris entre 0 et 3.");
        }

        this.enonce = enonce;
        // On copie la liste pour éviter qu'elle soit modifiée de l'extérieur.
        this.reponses = new ArrayList<String>(reponses);
        this.indexBonneReponse = indexBonneReponse;
    }

    public String getEnonce() {
        return enonce;
    }

    /** Retourne une copie de la liste des réponses. */
    public List<String> getReponses() {
        return new ArrayList<String>(reponses);
    }

    public int getIndexBonneReponse() {
        return indexBonneReponse;
    }
}
