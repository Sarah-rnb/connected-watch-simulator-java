import javax.swing.SwingUtilities;

/*
 * Cette classe contient uniquement la méthode main() qui démarre
 * l'interface graphique dans l'Event Dispatch Thread (EDT).
 */
public class Main {

    public static void main(String[] args) { 
	
		// Ouvre la fenêtre principale de la montre
        // en passant par le thread graphique de Swing
        SwingUtilities.invokeLater(new Runnable() {
			
		//La méthode run() contient le code qui sera exécuté par Swing.
            public void run() {
				  //execution du const principale
				  // Création de la fenêtre principale de l'application
                new FenetreApplication();
            }
        });
    }
}
