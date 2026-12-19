package rmi;

import model.Question;
import model.Quiz;
import model.Score;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/** Opérations que l'interface du professeur peut demander au serveur. */
public interface GestionQuiz extends Remote {
    void ajouterQuiz(Quiz quiz) throws RemoteException;

    void supprimerQuiz(String titreQuiz) throws RemoteException;

    void ajouterQuestion(String titreQuiz, Question question) throws RemoteException;

    void supprimerQuestion(String titreQuiz, int index) throws RemoteException;

    List<Question> obtenirQuestions(String titreQuiz) throws RemoteException;

    List<Quiz> obtenirQuiz() throws RemoteException;

    List<String> obtenirTitresQuiz() throws RemoteException;

    List<Score> obtenirScores() throws RemoteException;
}
