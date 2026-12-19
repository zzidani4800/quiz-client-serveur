package prof;

import model.Question;
import model.Quiz;
import model.Score;
import rmi.GestionQuiz;

import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.JTextArea;
import java.awt.GridLayout;
import java.rmi.Naming;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Interface Swing du professeur, reliée au serveur par RMI. */
public class ProfFrame {
    private final JFrame fenetre;
    private final JLabel message;
    private final GestionQuiz gestionQuiz;

    public ProfFrame(GestionQuiz gestionQuiz) {
        this.gestionQuiz = gestionQuiz;
        fenetre = new JFrame("Gestion des quiz - professeur");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setSize(520, 180);
        fenetre.setLocationRelativeTo(null);

        message = new JLabel("Choisissez une opération.");
        JButton boutonAjouterQuiz = new JButton("Ajouter un quiz");
        JButton boutonSupprimerQuiz = new JButton("Supprimer un quiz");
        JButton boutonAjouterQuestion = new JButton("Ajouter une question");
        JButton boutonSupprimerQuestion = new JButton("Supprimer une question");
        JButton boutonClassement = new JButton("Voir le classement");
        JButton boutonAfficherDonnees = new JButton("Afficher quiz et scores enregistrés");

        boutonAjouterQuiz.addActionListener(e -> ajouterQuiz());
        boutonSupprimerQuiz.addActionListener(e -> supprimerQuiz());
        boutonAjouterQuestion.addActionListener(e -> ajouterQuestion());
        boutonSupprimerQuestion.addActionListener(e -> supprimerQuestion());
        boutonClassement.addActionListener(e -> afficherClassement());
        boutonAfficherDonnees.addActionListener(e -> afficherDonneesEnregistrees());

        JPanel panneau = new JPanel(new GridLayout(0, 1, 5, 5));
        panneau.add(message);
        panneau.add(boutonAjouterQuiz);
        panneau.add(boutonSupprimerQuiz);
        panneau.add(boutonAjouterQuestion);
        panneau.add(boutonSupprimerQuestion);
        panneau.add(boutonClassement);
        panneau.add(boutonAfficherDonnees);
        fenetre.setContentPane(panneau);
    }

    private void ajouterQuiz() {
        String titre = demanderTexte("Titre du nouveau quiz :");
        if (titre == null) {
            return;
        }

        try {
            gestionQuiz.ajouterQuiz(new Quiz(titre));
            message.setText("Quiz ajouté : " + titre);
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    /** Supprime le quiz sélectionné après confirmation du professeur. */
    private void supprimerQuiz() {
        String titreQuiz = choisirQuiz("Choisissez le quiz à supprimer :");
        if (titreQuiz == null) {
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(fenetre,
                "Supprimer le quiz « " + titreQuiz + " » et toutes ses questions ?",
                "Confirmer la suppression", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            gestionQuiz.supprimerQuiz(titreQuiz);
            message.setText("Quiz supprimé : " + titreQuiz);
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ajouterQuestion() {
        String titreQuiz = choisirQuiz("Choisissez le quiz auquel ajouter une question :");
        if (titreQuiz == null) {
            return;
        }

        String enonce = demanderTexte("Énoncé de la question :");
        if (enonce == null) {
            return;
        }

        String[] reponses = new String[4];
        for (int i = 0; i < reponses.length; i++) {
            reponses[i] = demanderTexte("Réponse " + (i + 1) + " sur 4 :");
            if (reponses[i] == null) {
                return;
            }
        }

        try {
            String[] choixReponses = new String[reponses.length];
            for (int i = 0; i < reponses.length; i++) {
                choixReponses[i] = "Réponse " + (i + 1) + " : " + reponses[i];
            }
            JComboBox<String> listeBonneReponse = new JComboBox<String>(choixReponses);
            JPanel panneauBonneReponse = new JPanel(new GridLayout(0, 1));
            panneauBonneReponse.add(new JLabel("Sélectionnez la bonne réponse :"));
            panneauBonneReponse.add(listeBonneReponse);
            int resultat = JOptionPane.showConfirmDialog(fenetre, panneauBonneReponse,
                    "Choisissez la bonne réponse", JOptionPane.OK_CANCEL_OPTION);
            if (resultat != JOptionPane.OK_OPTION) {
                return;
            }

            Question question = new Question(enonce, Arrays.asList(reponses),
                    listeBonneReponse.getSelectedIndex());
            gestionQuiz.ajouterQuestion(titreQuiz, question);
            message.setText("Question ajoutée au quiz : " + titreQuiz);
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void supprimerQuestion() {
        String titreQuiz = choisirQuiz("Choisissez le quiz concerné :");
        if (titreQuiz == null) {
            return;
        }

        try {
            List<Question> questions = gestionQuiz.obtenirQuestions(titreQuiz);
            if (questions.isEmpty()) {
                JOptionPane.showMessageDialog(fenetre, "Ce quiz ne contient aucune question.");
                return;
            }

            String[] choixQuestions = new String[questions.size()];
            for (int i = 0; i < questions.size(); i++) {
                choixQuestions[i] = questions.get(i).getEnonce();
            }
            JComboBox<String> listeQuestions = new JComboBox<String>(choixQuestions);
            JPanel panneauChoix = new JPanel(new GridLayout(0, 1));
            panneauChoix.add(new JLabel("Choisissez la question à supprimer :"));
            panneauChoix.add(listeQuestions);

            int resultat = JOptionPane.showConfirmDialog(fenetre, panneauChoix,
                    "Supprimer une question", JOptionPane.OK_CANCEL_OPTION);
            if (resultat != JOptionPane.OK_OPTION) {
                return;
            }

            int indexQuestion = listeQuestions.getSelectedIndex();
            int confirmation = JOptionPane.showConfirmDialog(fenetre,
                    "Supprimer cette question ?\n\n" + choixQuestions[indexQuestion],
                    "Confirmer la suppression", JOptionPane.YES_NO_OPTION);
            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            // L'index choisi dans la liste sert au serveur pour supprimer la question.
            gestionQuiz.supprimerQuestion(titreQuiz, indexQuestion);
            message.setText("Question supprimée du quiz : " + titreQuiz);
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    /** Récupère les résultats par RMI et les affiche du meilleur au moins bon. */
    private void afficherClassement() {
        try {
            List<Score> scores = gestionQuiz.obtenirScores();
            if (scores.isEmpty()) {
                JOptionPane.showMessageDialog(fenetre, "Aucun participant n'a encore terminé de quiz.");
                return;
            }

            Collections.sort(scores, new Comparator<Score>() {
                @Override
                public int compare(Score premier, Score second) {
                    return Integer.compare(second.getPoints(), premier.getPoints());
                }
            });

            StringBuilder texte = new StringBuilder("Classement des participants :\n\n");
            for (int i = 0; i < scores.size(); i++) {
                Score score = scores.get(i);
                texte.append(i + 1).append(". ")
                        .append(score.getNomJoueur()).append(" — ")
                        .append(score.getTitreQuiz()).append(" : ")
                        .append(score.getPoints()).append(" point(s)\n");
            }
            JOptionPane.showMessageDialog(fenetre, texte.toString(),
                    "Classement", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    /** Affiche les quiz et les scores actuellement chargés par le serveur. */
    private void afficherDonneesEnregistrees() {
        try {
            List<Quiz> quiz = gestionQuiz.obtenirQuiz();
            List<Score> scores = gestionQuiz.obtenirScores();
            StringBuilder texte = new StringBuilder("QUIZ ENREGISTRÉS\n\n");

            if (quiz.isEmpty()) {
                texte.append("Aucun quiz.\n");
            }
            for (Quiz unQuiz : quiz) {
                texte.append("Quiz : ").append(unQuiz.getTitre()).append("\n");
                List<Question> questions = unQuiz.getQuestions();
                for (int i = 0; i < questions.size(); i++) {
                    Question question = questions.get(i);
                    texte.append("  ").append(i + 1).append(". ")
                            .append(question.getEnonce()).append("\n");
                    List<String> reponses = question.getReponses();
                    for (int j = 0; j < reponses.size(); j++) {
                        texte.append("     ").append(j + 1).append(". ")
                                .append(reponses.get(j));
                        if (j == question.getIndexBonneReponse()) {
                            texte.append(" (bonne réponse)");
                        }
                        texte.append("\n");
                    }
                }
                texte.append("\n");
            }

            texte.append("SCORES ENREGISTRÉS\n\n");
            if (scores.isEmpty()) {
                texte.append("Aucun score.\n");
            } else {
                for (Score score : scores) {
                    texte.append(score.getNomJoueur()).append(" — ")
                            .append(score.getTitreQuiz()).append(" : ")
                            .append(score.getPoints()).append(" point(s)\n");
                }
            }

            JTextArea zoneTexte = new JTextArea(texte.toString(), 22, 60);
            zoneTexte.setEditable(false);
            zoneTexte.setCaretPosition(0);
            JOptionPane.showMessageDialog(fenetre, new JScrollPane(zoneTexte),
                    "Données enregistrées", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    /** Affiche les quiz existants dans une liste déroulante. */
    private String choisirQuiz(String invite) {
        try {
            List<String> titres = gestionQuiz.obtenirTitresQuiz();
            if (titres.isEmpty()) {
                JOptionPane.showMessageDialog(fenetre, "Aucun quiz n'a encore été créé.");
                return null;
            }

            JComboBox<String> listeQuiz = new JComboBox<String>(titres.toArray(new String[0]));
            JPanel panneauChoix = new JPanel(new GridLayout(0, 1));
            panneauChoix.add(new JLabel("Sélectionnez un quiz dans la liste :"));
            panneauChoix.add(listeQuiz);
            int resultat = JOptionPane.showConfirmDialog(fenetre, panneauChoix, invite,
                    JOptionPane.OK_CANCEL_OPTION);
            if (resultat == JOptionPane.OK_OPTION) {
                return (String) listeQuiz.getSelectedItem();
            }
        } catch (Exception e) {
            afficherErreur(e);
        }
        return null;
    }

    /** Demande un texte et refuse une valeur vide. */
    private String demanderTexte(String invite) {
        String texte = JOptionPane.showInputDialog(fenetre, invite);
        if (texte == null) {
            return null;
        }
        if (texte.trim().isEmpty()) {
            JOptionPane.showMessageDialog(fenetre, "Cette valeur ne peut pas être vide.");
            return null;
        }
        return texte.trim();
    }

    private void afficherErreur(Exception e) {
        JOptionPane.showMessageDialog(fenetre,
                "L'opération a échoué : " + e.getMessage(),
                "Erreur RMI",
                JOptionPane.ERROR_MESSAGE);
    }

    private void afficher() {
        fenetre.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            GestionQuiz gestion = (GestionQuiz) Naming.lookup("rmi://localhost/GestionQuiz");
            SwingUtilities.invokeLater(() -> new ProfFrame(gestion).afficher());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Impossible de contacter le serveur RMI : " + e.getMessage(),
                    "Erreur de connexion",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
