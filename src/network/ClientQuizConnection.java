package network;

import model.Quiz;
import model.Score;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/** Gère les échanges de données entre l'interface et le serveur socket. */
public class ClientQuizConnection implements AutoCloseable {
    private final String adresseServeur;
    private final int port;

    private Socket socket;
    private ObjectOutputStream sortie;
    private ObjectInputStream entree;
    private Quiz quizChoisi;
    private int indexQuestion;

    public ClientQuizConnection(String adresseServeur, int port) {
        this.adresseServeur = adresseServeur;
        this.port = port;
    }

    /** Se connecte au serveur et récupère la liste des quiz. */
    public List<Quiz> connecter(String nomJoueur) throws IOException, ClassNotFoundException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(adresseServeur, port), 3000);

        // Les deux côtés créent d'abord leur flux de sortie pour éviter un blocage.
        sortie = new ObjectOutputStream(socket.getOutputStream());
        sortie.flush();
        entree = new ObjectInputStream(socket.getInputStream());

        sortie.writeUTF(nomJoueur);
        sortie.flush();

        Object objetRecu = entree.readObject();
        if (!(objetRecu instanceof List<?>)) {
            throw new IOException("Le serveur n'a pas envoyé une liste de quiz.");
        }

        List<Quiz> quizRecus = new ArrayList<Quiz>();
        for (Object objet : (List<?>) objetRecu) {
            if (!(objet instanceof Quiz)) {
                throw new IOException("La liste reçue contient un objet qui n'est pas un quiz.");
            }
            quizRecus.add((Quiz) objet);
        }
        return quizRecus;
    }

    /** Envoie le choix du joueur et récupère le quiz sélectionné. */
    public Quiz choisirQuiz(int index) throws IOException, ClassNotFoundException {
        sortie.writeInt(index);
        sortie.flush();

        boolean choixAccepte = entree.readBoolean();
        if (!choixAccepte) {
            throw new IOException(entree.readUTF());
        }

        Object objetRecu = entree.readObject();
        if (!(objetRecu instanceof Quiz)) {
            throw new IOException("Le serveur n'a pas envoyé le quiz attendu.");
        }

        quizChoisi = (Quiz) objetRecu;
        indexQuestion = 0;
        return quizChoisi;
    }

    /** Envoie une réponse et retourne le score après la dernière question. */
    public Score envoyerReponse(int indexReponse) throws IOException, ClassNotFoundException {
        if (quizChoisi == null) {
            throw new IllegalStateException("Aucun quiz n'a été choisi.");
        }
        if (indexReponse < 0 || indexReponse >= 4) {
            throw new IllegalArgumentException("L'index de réponse doit être compris entre 0 et 3.");
        }

        sortie.writeInt(indexReponse);
        sortie.flush();
        indexQuestion++;

        if (indexQuestion == quizChoisi.getQuestions().size()) {
            Object objetRecu = entree.readObject();
            if (!(objetRecu instanceof Score)) {
                throw new IOException("Le serveur n'a pas envoyé le score attendu.");
            }
            return (Score) objetRecu;
        }
        return null;
    }

    /** Ferme la socket et ses flux. */
    @Override
    public void close() throws IOException {
        if (socket != null) {
            socket.close();
        }
    }
}
