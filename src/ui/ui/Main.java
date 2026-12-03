package ui.ui;

import javax.swing.SwingUtilities;

public class Main {
        /**
     * Point d'entrée principal de l'application Swing.
     * @param args Arguments de la ligne de commande.
     * @author Anis
     */
    public static void main(String[] args) {
        /*créer la fenêtre et la rend visible. */
        SwingUtilities.invokeLater(() -> new FenetrePrincipale().setVisible(true));
    }
    
}
