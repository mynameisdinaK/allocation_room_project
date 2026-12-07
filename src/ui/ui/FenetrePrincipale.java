package ui.ui;

import algorithm.AffectationNaive;
import algorithm.Jalousie;
import domain.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FenetrePrincipale extends JFrame {

    private Groupe groupe;
    private Affectation affectationCourante;

    private CardLayout menu = new CardLayout();
    private JPanel panneauContenu = new JPanel(menu);
    private JButton boutonAccueil, boutonGroupe, boutonAffectation, boutonResultats;
    private JPanel panelListePersonnes, panelAffectation, panelResultats;
    private JLabel labelScore;
    private JTextField champTaille;


    /**
     * Constructeur de la classe FenetrePrincipale.
     * Initialise la fenêtre principale, la navigation et les différentes pages.
     * @author Anis
     */
    public FenetrePrincipale() {
        setTitle("Projet PAA - Organisation des chambres pour un voyage de groupe ");
        setSize(950, 650);                                
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);   //ferme le programme lorsque l'on ferme la fenêtre
        setLocationRelativeTo(null);                      //positionner la fenêtre au centre de l'écran

        //barre latérale
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(210, 650));
        sidebar.setBackground(new Color(23, 37, 84));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel titreMenu = new JLabel("MENU");
        titreMenu.setForeground(Color.LIGHT_GRAY);
        titreMenu.setFont(new Font("Arial", Font.BOLD, 12));
        titreMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(titreMenu);
        sidebar.add(Box.createVerticalStrut(15));

        boutonAccueil = creerBoutonMenu("Accueil");
        boutonGroupe = creerBoutonMenu("Groupe & Membres");
        boutonAffectation = creerBoutonMenu("Affectation");
        boutonResultats = creerBoutonMenu("Résultats");

        sidebar.add(boutonAccueil);
        sidebar.add(Box.createVerticalStrut(10));  //Ajoute un espace vertical de 10 pixels entre chaque section
        sidebar.add(boutonGroupe);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(boutonAffectation);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(boutonResultats);

        boutonAccueil.addActionListener(e -> menu.show(panneauContenu, "accueil"));
        boutonGroupe.addActionListener(e -> menu.show(panneauContenu, "groupe"));
        boutonResultats.addActionListener(e -> { rafraichirResultats(); menu.show(panneauContenu, "resultat"); });
        boutonAffectation.addActionListener(e -> {
            if (affectationCourante == null) {
                calculerAffectation();
            }
            if (affectationCourante != null) {
                lancerAffectation();
                menu.show(panneauContenu, "affect");
            }
        });

        panneauContenu.add(creerPageAccueil(), "accueil");
        panneauContenu.add(creerPageGroupe(), "groupe");
        panneauContenu.add(creerPageAffectation(), "affect");
        panneauContenu.add(creerPageResultats(), "resultat");

        add(sidebar, BorderLayout.WEST);
        add(panneauContenu, BorderLayout.CENTER);
        
        activerBoutons(false);
        menu.show(panneauContenu, "accueil");
    }

    /**
     * Calcule l'affectation de départ (affectation naïve) du groupe courant et la range dans {@code affectationCourante}.
     * @author Dina
     */
private void calculerAffectation() {
    Map<Personne, PreferencesIssue> problemes;

    try {
        problemes = groupe.verifierPreferences();
        if (!problemes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Certaines préférences sont incomplètes ou invalides.", "Erreur", JOptionPane.ERROR_MESSAGE);
            menu.show(panneauContenu, "groupe");
        } else {
            affectationCourante = AffectationNaive.affectationNaive(groupe.getPersonnes());
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}

    /**
     * Crée et configure un bouton pour le menu latéral.
     * @param texte Le libellé (texte) du bouton.
     * @return Le bouton configuré.
     * @author Anis
     */
    private JButton creerBoutonMenu(String texte) {
        JButton b = new JButton(texte);
        b.setMaximumSize(new Dimension(180, 38));
        b.setPreferredSize(new Dimension(180, 38));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(23, 37, 84));
        b.setFont(new Font("Arial", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(5, 10, 5, 10));
        return b;
    }

    /**
     * Active ou désactive les boutons des onglets de calcul (affectation et résultats).
     * @param actif Vrai pour activer, faux pour désactiver.
     * @author Anis
     */
    private void activerBoutons(boolean actif) {
        boutonAffectation.setEnabled(actif);
        boutonResultats.setEnabled(actif);
    }

    /**
     * Crée et retourne le panneau de la page d'accueil de présentation du projet.
     * @return Le JPanel de l'accueil.
     * @author Anis
     */
    private JPanel creerPageAccueil() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(241, 245, 249));

        JPanel cadre = new JPanel();
        cadre.setLayout(new BoxLayout(cadre, BoxLayout.Y_AXIS));
        cadre.setBackground(Color.WHITE);
        cadre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(30, 40, 30, 40)
        ));

        JLabel titre = new JLabel("Organisation des chambres pour un voyage de groupe");
        titre.setFont(new Font("Arial", Font.BOLD, 18));
        titre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea desc = new JTextArea(
            "Ce logiciel aide l'organisateur à attribuer des chambres aux participants en tenant compte " +
            "de leurs préférences personnelles et des relations conflictuelles ('ne s'aiment pas') afin de " +
            "minimiser le nombre de personnes jalouses.\n\n" +
            "Instructions :\n" +
            "1. Rendez-vous dans l'onglet 'Groupe & Membres' pour définir la taille du groupe.\n" +
            "2. Cliquez sur chaque membre pour configurer ses préférences et ses conflits (réciproques).\n" +
            "3. Lancez l'affectation naïve pour obtenir une première répartition et évaluer le coût."
        );
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setFont(new Font("Arial", Font.PLAIN, 13));
        desc.setBackground(Color.WHITE);
        desc.setPreferredSize(new Dimension(450, 160));

        JButton boutonSuivant = new JButton("Commencer");
        boutonSuivant.setFont(new Font("Arial", Font.BOLD, 13));
        boutonSuivant.setAlignmentX(Component.CENTER_ALIGNMENT);
        boutonSuivant.addActionListener(e -> menu.show(panneauContenu, "groupe"));

        cadre.add(titre);
        cadre.add(Box.createVerticalStrut(15));
        cadre.add(desc);
        cadre.add(Box.createVerticalStrut(20));
        cadre.add(boutonSuivant);

        p.add(cadre);
        return p;
    }

    /**
     * Crée et retourne le panneau de gestion du groupe et de la liste des membres.
     * @return Le JPanel de la page groupe.
     * @author Anis
     */
    private JPanel creerPageGroupe() {
        JPanel p = new JPanel(new BorderLayout(15, 15));
        p.setBackground(new Color(241, 245, 249));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel nord = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        nord.setBackground(Color.WHITE);
        nord.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        champTaille = new JTextField(6);
        JButton boutonCreer = new JButton("Créer le groupe");
        
        boutonCreer.addActionListener(e -> {
            try {
                groupe = new Groupe(Integer.parseInt(champTaille.getText().trim()));
                affectationCourante = null;
                rafraichirMembres();
                activerBoutons(true);
                JOptionPane.showMessageDialog(this, "Groupe créé avec succès.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Nombre invalide (1 à 26).", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        nord.add(new JLabel("Taille du groupe :"));
        nord.add(champTaille);
        nord.add(boutonCreer);
        nord.add(new JLabel(" (Cliquez sur un membre pour le configurer)"));

        panelListePersonnes = new JPanel(new GridLayout(0, 5, 10, 10));
        panelListePersonnes.setBackground(new Color(241, 245, 249));

        JScrollPane scroll = new JScrollPane(panelListePersonnes);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(241, 245, 249));

        p.add(nord, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    /**
     * Rafraîchit et affiche la grille des boutons de chaque membre dans l'interface.
     * @author Anis
     */
    private void rafraichirMembres() {
        panelListePersonnes.removeAll();
        for (Personne p : groupe.getPersonnes()) {
            JButton carte = new JButton("<html><center><b>Membre " + p.getNom() + "</b></center></html>");
            carte.setPreferredSize(new Dimension(110, 50));
            carte.setBackground(Color.WHITE);
            carte.setFont(new Font("Arial", Font.PLAIN, 12));
            carte.setFocusPainted(false);
            carte.setToolTipText("Cliquer pour configurer");
            carte.addActionListener(e -> ouvrirConfiguration(p));
            panelListePersonnes.add(carte);
        }
        panelListePersonnes.revalidate();
        panelListePersonnes.repaint();
    }

    /**
     * Ouvre une boîte de dialogue pour configurer les préférences de chambres et les conflits d'un membre.
     * @param p La personne à configurer.
     * @author Anis
     */
    private void ouvrirConfiguration(Personne p) {
        JDialog dialog = new JDialog(this, "Configuration - Membre " + p.getNom(), true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(15, 15, 15, 15));
        form.setBackground(Color.WHITE);

        List<Integer> currentPrefs = p.getPreferences().getChambresPref();
        String prefTexte = currentPrefs.isEmpty() ? "" : currentPrefs.toString().replaceAll("[\\[\\],]", "");

        JTextField txtPrefs = new JTextField(prefTexte, 20);
        txtPrefs.setFont(new Font("Arial", Font.PLAIN, 13));

        form.add(new JLabel("Préférences de chambres (ex: 1 2 3) :"));
        form.add(Box.createVerticalStrut(5));
        form.add(txtPrefs);
        form.add(Box.createVerticalStrut(15));

        form.add(new JLabel("Conflits (Personnes non aimées - Réciproque) :"));
        form.add(Box.createVerticalStrut(5));

        JPanel panelConflits = new JPanel(new GridLayout(0, 2, 5, 5));
        panelConflits.setBackground(Color.WHITE);
        List<JCheckBox> checks = new ArrayList<>();
        List<Personne> autresList = new ArrayList<>();

        for (Personne autre : groupe.getPersonnes()) {
            if (autre.equals(p)) continue;
            JCheckBox chk = new JCheckBox("Déteste " + autre.getNom());
            chk.setBackground(Color.WHITE);
            chk.setFont(new Font("Arial", Font.PLAIN, 12));
            chk.setSelected(p.naimePas(autre));
            checks.add(chk);
            autresList.add(autre);
            panelConflits.add(chk);
        }

        form.add(new JScrollPane(panelConflits));

        JButton boutonSave = new JButton("Enregistrer");
        boutonSave.setFont(new Font("Arial", Font.BOLD, 13));
        boutonSave.addActionListener(e -> {
            try {
                // Enregistrement des préférences
                List<Integer> prefs = new ArrayList<>();
                for (String s : txtPrefs.getText().trim().split("\\s+")) {
                    if (!s.isEmpty()) prefs.add(Integer.parseInt(s));
                }
                groupe.definirPreferences(p, prefs);

                // Enregistrement des conflits avec symétrie forcée (si A déteste B alors B déteste A)
                for (int i = 0; i < autresList.size(); i++) {
                    Personne autre = autresList.get(i);
                    boolean coche = checks.get(i).isSelected();

                    if (coche) {
                        // Forcer la relation dans les deux sens si elle n'existait pas déjà
                        if (!p.naimePas(autre)) {
                            groupe.ajouterRelation(p, autre);
                        }
                    } else {
                        // Retirer la relation dans les deux sens
                        p.getPersonnesNonAimees().remove(autre);
                        autre.getPersonnesNonAimees().remove(p);
                    }
                }
                affectationCourante = null;
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Erreur de saisie : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(boutonSave, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * Crée et retourne le panneau de l'affectation et des échanges manuels.
     * @return Le JPanel de la page affectation.
     * @author Anis
     */
    private JPanel creerPageAffectation() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(new Color(241, 245, 249));
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        labelScore = new JLabel("Coût actuel (personnes jalouses) : -");
        labelScore.setFont(new Font("Arial", Font.BOLD, 14));
        panelAffectation = new JPanel(new GridLayout(0, 1, 5, 5));
        panelAffectation.setBackground(Color.WHITE);

        p.add(labelScore, BorderLayout.NORTH);
        p.add(new JScrollPane(panelAffectation), BorderLayout.CENTER);
        return p;
    }

    /**
     * Vérifie la validité des préférences, exécute l'affectation naïve et affiche le coût.
     * @author Anis
     */
    private void lancerAffectation() {
        try {
            panelAffectation.removeAll();

            int cout = Jalousie.calculerCout(groupe.getPersonnes(), affectationCourante);
            labelScore.setText("Nombre de personnes jalouses (Coût) : " + cout);

            for (Personne p : groupe.getPersonnes()) {
                JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT));
                ligne.setBackground(Color.WHITE);
                JLabel lbl = new JLabel("Membre " + p.getNom() + " -> Chambre " + affectationCourante.chambreDe(p));
                lbl.setPreferredSize(new Dimension(200, 25));
                lbl.setFont(new Font("Arial", Font.PLAIN, 13));

                JComboBox<Personne> cb = new JComboBox<>();
                for (Personne autre : groupe.getPersonnes()) if (!autre.equals(p)) cb.addItem(autre);

                JButton boutonEchanger = new JButton("Échanger");
                boutonEchanger.addActionListener(e -> {
                    affectationCourante.echangerChambres(p, (Personne) cb.getSelectedItem());
                    lancerAffectation();
                });

                ligne.add(lbl);
                ligne.add(new JLabel("Avec :"));
                ligne.add(cb);
                ligne.add(boutonEchanger);
                panelAffectation.add(ligne);
            }
            panelAffectation.revalidate();
            panelAffectation.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Crée et retourne le panneau de synthèse finale des résultats.
     * @return Le JPanel de la page résultats.
     * @author Anis
     */
    private JPanel creerPageResultats() {
        panelResultats = new JPanel(new BorderLayout());
        panelResultats.setBackground(new Color(241, 245, 249));
        panelResultats.setBorder(new EmptyBorder(20, 20, 20, 20));
        return panelResultats;
    }

    /**
     * Met à jour le texte affiché dans la page des résultats selon l'affectation courante.
     * @author Anis
     */
    private void rafraichirResultats() {
        panelResultats.removeAll();
        if (affectationCourante == null) {
            panelResultats.add(new JLabel("Aucune affectation calculée.", JLabel.CENTER), BorderLayout.CENTER);
            return;
        }
        JTextArea area = new JTextArea(affectationCourante.toString());
        area.setEditable(false);
        panelResultats.add(new JScrollPane(area), BorderLayout.CENTER);
        panelResultats.revalidate();
        panelResultats.repaint();
    }

}