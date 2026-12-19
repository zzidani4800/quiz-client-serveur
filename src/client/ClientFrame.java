package client;

import model.Question;
import model.Quiz;
import model.Score;
import network.ClientQuizConnection;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/** Interface Swing très simple utilisée par un étudiant pour jouer au quiz. */
public class ClientFrame {
    private final JFrame fenetre;
    private final JLabel labelStatut;
    private final JLabel labelQuestion;
    private final JPanel panneauReponses;
    private final JRadioButton[] boutonsReponse;
    private final ButtonGroup groupeReponses;
    private final JButton boutonConnexion;
    private final JButton boutonChoisirQuiz;
    private final JButton boutonValider;

    private ClientQuizConnection connexion;
    private List<Quiz> quizDisponibles;
    private Quiz quizCourant;
    private int indexQuestion;

    public ClientFrame() {
        fenetre = new JFrame("Quiz - étudiant");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(520, 360);
        fenetre.setLocationRelativeTo(null);

        labelStatut = new JLabel("Connectez-vous au serveur pour commencer.");
        labelQuestion = new JLabel("Aucune question affichée.");
        panneauReponses = new JPanel(new GridLayout(4, 1));
        boutonsReponse = new JRadioButton[4];
        groupeReponses = new ButtonGroup();

        // Création des quatre boutons radio pour les réponses possibles.
        for (int i = 0; i < boutonsReponse.length; i++) {
            boutonsReponse[i] = new JRadioButton();
            boutonsReponse[i].setEnabled(false);
            groupeReponses.add(boutonsReponse[i]);
            panneauReponses.add(boutonsReponse[i]);
        }
        panneauReponses.setVisible(false);

        boutonConnexion = new JButton("Se connecter");
        boutonChoisirQuiz = new JButton("Choisir un quiz");
        boutonValider = new JButton("Valider la réponse");
        boutonChoisirQuiz.setEnabled(false);
        boutonValider.setEnabled(false);

        construireInterface();
        boutonConnexion.addActionListener(e -> connecter());
        boutonChoisirQuiz.addActionListener(e -> choisirQuiz());
        boutonValider.addActionListener(e -> validerReponse());
    }

    private void construireInterface() {
        JPanel panneauPrincipal = new JPanel(new BorderLayout(10, 10));
        panneauPrincipal.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panneauPrincipal.add(labelStatut, BorderLayout.NORTH);

        JPanel panneauCentral = new JPanel(new BorderLayout(8, 8));
        panneauCentral.add(labelQuestion, BorderLayout.NORTH);
        panneauCentral.add(panneauReponses, BorderLayout.CENTER);
        panneauPrincipal.add(panneauCentral, BorderLayout.CENTER);

        JPanel panneauBoutons = new JPanel(new FlowLayout());
        panneauBoutons.add(boutonConnexion);
        panneauBoutons.add(boutonChoisirQuiz);
        panneauBoutons.add(boutonValider);
        panneauPrincipal.add(panneauBoutons, BorderLayout.SOUTH);

        fenetre.setContentPane(panneauPrincipal);
    }

    /** Demande le nom du joueur, puis récupère la liste des quiz en arrière-plan. */
    private void connecter() {
        String nomJoueur = JOptionPane.showInputDialog(fenetre, "Quel est votre nom ?");
        if (nomJoueur == null) {
            return;
        }
        if (nomJoueur.trim().isEmpty()) {
            JOptionPane.showMessageDialog(fenetre, "Le nom ne peut pas être vide.");
            return;
        }

        boutonConnexion.setEnabled(false);
        labelStatut.setText("Connexion au serveur...");
        ClientQuizConnection nouvelleConnexion = new ClientQuizConnection("localhost", 5000);

        new SwingWorker<List<Quiz>, Void>() {
            @Override
            protected List<Quiz> doInBackground() throws Exception {
                return nouvelleConnexion.connecter(nomJoueur.trim());
            }

            @Override
            protected void done() {
                try {
                    quizDisponibles = get();
                    connexion = nouvelleConnexion;
                    if (quizDisponibles.isEmpty()) {
                        fermerConnexion();
                        boutonConnexion.setEnabled(true);
                        labelStatut.setText("Le serveur ne propose aucun quiz.");
                    } else {
                        boutonChoisirQuiz.setEnabled(true);
                        labelStatut.setText("Connecté. Choisissez un quiz.");
                    }
                } catch (Exception e) {
                    fermerConnexion(nouvelleConnexion);
                    afficherErreur(e);
                }
            }
        }.execute();
    }

    /** Affiche une boîte de dialogue pour sélectionner un quiz. */
    private void choisirQuiz() {
        String[] titres = new String[quizDisponibles.size()];
        for (int i = 0; i < quizDisponibles.size(); i++) {
            titres[i] = quizDisponibles.get(i).getTitre();
        }

        int choix = JOptionPane.showOptionDialog(
                fenetre,
                "Sélectionnez le quiz à jouer :",
                "Choisir un quiz",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                titres,
                titres[0]
        );
        if (choix < 0) {
            return;
        }

        boutonChoisirQuiz.setEnabled(false);
        labelStatut.setText("Chargement du quiz...");
        new SwingWorker<Quiz, Void>() {
            @Override
            protected Quiz doInBackground() throws Exception {
                return connexion.choisirQuiz(choix);
            }

            @Override
            protected void done() {
                try {
                    quizCourant = get();
                    indexQuestion = 0;
                    // Une fois dans le quiz, ces actions ne sont plus utiles.
                    boutonConnexion.setVisible(false);
                    boutonChoisirQuiz.setVisible(false);
                    panneauReponses.setVisible(true);
                    afficherQuestion();
                } catch (Exception e) {
                    afficherErreur(e);
                }
            }
        }.execute();
    }

    /** Affiche la question courante et ses quatre réponses. */
    private void afficherQuestion() {
        Question question = quizCourant.getQuestions().get(indexQuestion);
        labelQuestion.setText("Question " + (indexQuestion + 1) + " / "
                + quizCourant.getQuestions().size() + " : " + question.getEnonce());

        List<String> reponses = question.getReponses();
        groupeReponses.clearSelection();
        for (int i = 0; i < boutonsReponse.length; i++) {
            boutonsReponse[i].setText(reponses.get(i));
            boutonsReponse[i].setEnabled(true);
        }

        labelStatut.setText("Quiz : " + quizCourant.getTitre());
        boutonValider.setEnabled(true);
        fenetre.revalidate();
        fenetre.repaint();
    }

    /** Envoie la réponse sélectionnée et affiche la question suivante ou le score. */
    private void validerReponse() {
        int indexReponse = -1;
        for (int i = 0; i < boutonsReponse.length; i++) {
            if (boutonsReponse[i].isSelected()) {
                indexReponse = i;
                break;
            }
        }
        if (indexReponse < 0) {
            JOptionPane.showMessageDialog(fenetre, "Sélectionnez une réponse.");
            return;
        }

        final int reponseChoisie = indexReponse;
        boutonValider.setEnabled(false);
        for (JRadioButton bouton : boutonsReponse) {
            bouton.setEnabled(false);
        }

        new SwingWorker<Score, Void>() {
            @Override
            protected Score doInBackground() throws Exception {
                return connexion.envoyerReponse(reponseChoisie);
            }

            @Override
            protected void done() {
                try {
                    Score score = get();
                    if (score != null) {
                        afficherResultat(score);
                    } else {
                        indexQuestion++;
                        afficherQuestion();
                    }
                } catch (Exception e) {
                    afficherErreur(e);
                }
            }
        }.execute();
    }

    /** Affiche le score final calculé par le serveur. */
    private void afficherResultat(Score score) {
        labelStatut.setText("Quiz terminé.");
        panneauReponses.setVisible(false);
        labelQuestion.setText("Résultat : " + score.getPoints() + " point(s).");
        JOptionPane.showMessageDialog(fenetre,
                score.getNomJoueur() + " : " + score.getPoints() + " point(s) au quiz « "
                        + score.getTitreQuiz() + " ».");

        fermerConnexion();
        boutonConnexion.setEnabled(false);
        boutonChoisirQuiz.setEnabled(false);
        boutonValider.setEnabled(false);
    }

    /** Affiche une erreur réseau et libère la connexion si nécessaire. */
    private void afficherErreur(Exception erreur) {
        Throwable cause = erreur.getCause();
        String message = cause == null ? erreur.getMessage() : cause.getMessage();
        JOptionPane.showMessageDialog(fenetre,
                "La communication avec le serveur a échoué : " + message,
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        fermerConnexion();
        boutonConnexion.setEnabled(true);
        boutonChoisirQuiz.setEnabled(false);
        boutonValider.setEnabled(false);
        labelStatut.setText("Connexion interrompue.");
    }

    private void fermerConnexion() {
        fermerConnexion(connexion);
        connexion = null;
    }

    private void fermerConnexion(ClientQuizConnection connexionAFermer) {
        if (connexionAFermer != null) {
            try {
                connexionAFermer.close();
            } catch (Exception e) {
                // La fermeture est une opération de nettoyage, on ignore son erreur ici.
            }
        }
    }

    public void afficher() {
        fenetre.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientFrame().afficher());
    }
}
