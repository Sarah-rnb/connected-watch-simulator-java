import java.awt.*;

/*
 * Cette classe représente l'affichage du rythme cardiaque sur la montre.
 * Elle hérite de ElementMontre, donc elle récupère la position,
 * la visibilité et la couleur de base.
 */
public class RythmeCardiaque extends ElementMontre {

    /** Valeur du rythme cardiaque en battements par minute. */
    private int bpm;

    /* Constructeur : crée l'élément à la position donnée.
     * La valeur par défaut est 72 BPM.*/
	 
    public RythmeCardiaque(int posX, int posY) {
        super("rythmeCardiaque", posX, posY); // appelle au const delem montre
        this.bpm = 72;
    }

    /* Dessine l'indicateur de rythme cardiaque :
     *  1. Un cœur rouge (symbole unicode U+2665)
     *  2. La valeur "XX bpm" à côté (couleurElement) */
    @Override
    public void dessiner(Graphics2D g2, int centreX, int centreY, int rayon, Montre montre) {
        if (!visible) return;

        int x = centreX + posX;
        int y = centreY + posY;

        // Cœur rouge fixe (couleur sémantique, indépendante de couleurElement)
        g2.setColor(new Color(220, 60, 60));
        g2.setFont(new Font("Arial", Font.PLAIN, 13));
        g2.drawString("\u2665", x - 28, y + 5);

        // Valeur BPM (couleur personnalisable)
        g2.setColor(couleurElement);
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        g2.drawString(bpm + " bpm", x - 14, y + 5);
    }

    /**
     * Sérialise cet élément pour la sauvegarde.
     * Format : "rythmeCardiaque,posX,posY,bpm,R,G,B"
     */
    @Override
    public String versTexte() {
        return "rythmeCardiaque," + posX + "," + posY + "," + bpm + "," + couleurEnTexte();
    }

    /** @return la valeur actuelle en BPM */
    public int getBpm() { return bpm; }

    /** @param bpm nouvelle valeur BPM */
    public void setBpm(int bpm) { this.bpm = bpm; }
}
