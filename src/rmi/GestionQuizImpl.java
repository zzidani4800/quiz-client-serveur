package rmi;

import model.Question;
import model.Quiz;
import model.Score;
import storage.StockageDonnees;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

/** Implémente les opérations RMI sur les quiz et les scores du serveur. */
public class GestionQuizImpl extends UnicastRemoteObject implements GestionQuiz {
    private final List<Quiz> quizDisponibles;
    private final List<Score> scores;
    private final String fichierDonnees;

    public GestionQuizImpl(List<Quiz> quizDisponibles, List<Score> scores,
                           String fichierDonnees) throws RemoteException {
        super();
        this.quizDisponibles = quizDisponibles;
        this.scores = scores;
        this.fichierDonnees = fichierDonnees;
    }

    @Override
    public void ajouterQuiz(Quiz quiz) throws RemoteException {
        if (quiz == null) {
            throw new RemoteException("Le quiz ne peut pas être nul.");
        }

        synchronized (quizDisponibles) {
            for (Quiz quizExistant : quizDisponibles) {
                if (quizExistant.getTitre().equalsIgnoreCase(quiz.getTitre())) {
                    throw new RemoteException("Un quiz avec ce titre existe déjà.");
                }
            }
            quizDisponibles.add(quiz);
        }
        sauvegarderDonnees();
    }

    @Override
    public void supprimerQuiz(String titreQuiz) throws RemoteException {
        synchronized (quizDisponibles) {
            Quiz quizASupprimer = trouverQuiz(titreQuiz);
            quizDisponibles.remove(quizASupprimer);
        }
        sauvegarderDonnees();
    }

    @Override
    public void ajouterQuestion(String titreQuiz, Question question) throws RemoteException {
        if (question == null) {
            throw new RemoteException("La question ne peut pas être nulle.");
        }

        synchronized (quizDisponibles) {
            Quiz quiz = trouverQuiz(titreQuiz);
            quiz.ajouterQuestion(question);
        }
        sauvegarderDonnees();
    }

    @Override
    public void supprimerQuestion(String titreQuiz, int index) throws RemoteException {
        synchronized (quizDisponibles) {
            Quiz quiz = trouverQuiz(titreQuiz);
            try {
                quiz.supprimerQuestion(index);
            } catch (IndexOutOfBoundsException e) {
                throw new RemoteException("L'index de question n'existe pas.", e);
            }
        }
        sauvegarderDonnees();
    }

    @Override
    public List<Question> obtenirQuestions(String titreQuiz) throws RemoteException {
        synchronized (quizDisponibles) {
            Quiz quiz = trouverQuiz(titreQuiz);
            return quiz.getQuestions();
        }
    }

    @Override
    public List<Quiz> obtenirQuiz() {
        List<Quiz> copie = new ArrayList<Quiz>();
        synchronized (quizDisponibles) {
            copie.addAll(quizDisponibles);
        }
        return copie;
    }

    @Override
    public List<String> obtenirTitresQuiz() {
        List<String> titres = new ArrayList<String>();
        synchronized (quizDisponibles) {
            for (Quiz quiz : quizDisponibles) {
                titres.add(quiz.getTitre());
            }
        }
        return titres;
    }

    @Override
    public List<Score> obtenirScores() {
        synchronized (scores) {
            return new ArrayList<Score>(scores);
        }
    }

    /** Recherche un quiz par son titre. À appeler avec le verrou de la liste. */
    private Quiz trouverQuiz(String titreQuiz) throws RemoteException {
        if (titreQuiz != null) {
            for (Quiz quiz : quizDisponibles) {
                if (quiz.getTitre().equalsIgnoreCase(titreQuiz)) {
                    return quiz;
                }
            }
        }
        throw new RemoteException("Le quiz demandé n'existe pas.");
    }

    /** Enregistre immédiatement les changements effectués par le professeur. */
    private void sauvegarderDonnees() {
        try {
            StockageDonnees.sauvegarder(fichierDonnees, quizDisponibles, scores);
        } catch (IOException e) {
            System.out.println("Erreur pendant la sauvegarde : " + e.getMessage());
        }
    }
}
