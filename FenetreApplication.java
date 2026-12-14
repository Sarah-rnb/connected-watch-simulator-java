import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.event.*;

/* Fenêtre principale hérite de JFrame (une fenêtre Swing) */
public class FenetreApplication extends JFrame {

    /*le modèle principal courant miseajour: remplacerMontre(). */
    private Montre	montre;

    /*la zone qui dessine la montre*/
    private PanneauMontre   panneauMontre;

    /*la zone avec les réglages */
    private PanneauControle panneauControle;

    /* Timer Swing : déclenche un repaint chaque seconde dans l'EDT. */
    private Timer	minuterie; //le timer qui rafraîchit l’affichage

     // JScrollPane enveloppant le panneau de contrôle dans une zone scrollable.
     //Gardé en champ pour que le curseur de largeur puisse le redimensionner.
    private JScrollPane     scrollControle;

    /* contructeur principale
     * Construit et affiche la fenêtre principale.
     * Initialise la montre, les panneaux, le curseur de largeur et le Timer.
     */
    public FenetreApplication() {
        super("Montre Connectée - Simulateur");

        //Création de la montre avec ses éléments par défaut
        montre = new Montre();
        montre.ajouterElement(new Batterie(0, 35));
        montre.ajouterElement(new RythmeCardiaque(-50, -65));
        montre.ajouterElement(new DateElement(50, -65));
        montre.ajouterElement(new Secondes(55, 12));
        montre.ajouterElement(new Temperature(0, 85));

        // Création des panneaux 
        panneauMontre   = new PanneauMontre(montre); //reçoit la montre pour pouvoir la dessiner
        panneauControle = new PanneauControle(this, montre, panneauMontre);
												//fenetre actuelle
        // ScrollPane pour la panneauMontre : permet au boîtier de grandir sans agrandir la fenêtre
        JScrollPane scrollMontre = new JScrollPane(panneauMontre);
        scrollMontre.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollMontre.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollMontre.setBorder(null);
        scrollMontre.getViewport().setBackground(new Color(35, 35, 35));

        // ScrollPane pour le panneau de contrôle (scroll vertical si écran petit)
        scrollControle = new JScrollPane(panneauControle);
        scrollControle.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollControle.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		//on  fixe une taille de départ : 340 x 600.
        scrollControle.setPreferredSize(new Dimension(340, 600));
        scrollControle.setBorder(null);

        // --- Curseur de largeur du panneau de contrôle (barre du bas) ---
        // Plage : 200 à 600 px, valeur initiale 340 px
        JSlider sliderLargeurControle = new JSlider(JSlider.HORIZONTAL, 200, 600, 340);
		//on configure son apparence : 
        sliderLargeurControle.setMajorTickSpacing(100);
        sliderLargeurControle.setMinorTickSpacing(20);
        sliderLargeurControle.setPaintTicks(true);
        sliderLargeurControle.setPaintLabels(true);
        sliderLargeurControle.setFont(new Font("Arial", Font.PLAIN, 9));
        sliderLargeurControle.setBackground(new Color(40, 40, 40));
        sliderLargeurControle.setForeground(new Color(180, 180, 180));
        sliderLargeurControle.setToolTipText("Largeur du panneau de contrôle");

        JLabel labelLargeur = new JLabel("  Largeur panneau : ");
        labelLargeur.setForeground(new Color(180, 180, 180));
        labelLargeur.setFont(new Font("Arial", Font.PLAIN, 11));
        labelLargeur.setBackground(new Color(40, 40, 40));
        labelLargeur.setOpaque(true);
		
		//panneau du bas avec texte a gauche et slider au centre
        JPanel panneauBasSlider = new JPanel(new BorderLayout(4, 0));
        panneauBasSlider.setBackground(new Color(40, 40, 40));
        panneauBasSlider.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        panneauBasSlider.add(labelLargeur,            BorderLayout.WEST);
        panneauBasSlider.add(sliderLargeurControle,   BorderLayout.CENTER);

        /* Listener : redimensionne scrollControle SANS toucher à la fenêtre 
		À chaque fois que l’utilisateur bouge le slider :
				on lit sa valeur,
				on change la taille préférée de scrollControle,
				on demande à Swing de recalculer l’affichage avec revalidate() puis repaint() */
        sliderLargeurControle.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int largeur = sliderLargeurControle.getValue();
                int hauteur = scrollControle.getHeight();
                scrollControle.setPreferredSize(new Dimension(largeur, hauteur > 0 ? hauteur : 600));
                scrollControle.revalidate();
                getContentPane().revalidate();
                getContentPane().repaint();
            }
        });

        //  Mise en place du layout  (organisation de a fenêtre)
        this.setLayout(new BorderLayout());
        this.add(scrollMontre,     BorderLayout.CENTER);
        this.add(scrollControle,   BorderLayout.EAST);
        this.add(panneauBasSlider, BorderLayout.SOUTH); // le bas cintient le slider de la largeur

        // --- Timer : rafraîchit la montre chaque seconde ---
        // en heure système, on relit l’heure réelle en redessinant,
		//heure manuelle, on simule l’écoulement du temps.
        minuterie = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (montre.isHeureManuelle()) {
                    montre.avancerUneSeconde();
                    panneauControle.rafraichirHeureManuelleAffichee();
                }
                panneauMontre.repaint();
            }
        });
        minuterie.setInitialDelay(0);
        minuterie.start();

        // Réglages de la fenêtre 
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//ferme complètement l’application quand on ferme la fenêtre
        this.setSize(1000, 700);                          // taille fixe,
        this.setMinimumSize(new Dimension(800, 500));
        this.setLocationRelativeTo(null);                  // centrage à l'écran
        this.setVisible(true);							//affiche la fenetre
    }

    /**
     * Point d'entrée unique pour remplacer la montre courante.
     *
     * Met à jour simultanément :
     *   - la référence locale (utilisée par le Timer)
     *   - la référence dans PanneauMontre
     *   - la référence dans PanneauControle
     *   - les contrôles du panneau (rafraichirControles)
     *
     * Appelé par PanneauControle après un chargement depuis fichier.
     *
     * @param nouvelleMontre la montre chargée depuis le fichier .properties
     */
    public void remplacerMontre(Montre nouvelleMontre) {
        this.montre = nouvelleMontre;
        panneauMontre.setMontre(nouvelleMontre);
        panneauControle.setMontre(nouvelleMontre);
        panneauControle.rafraichirControles();
        panneauMontre.repaint();
    }
}
