import java.awt.*;

/**
 * Élément optionnel : indicateur de niveau de batterie.
 *
 * Affiche une icône de batterie (rectangle + borne positive) avec :
 *   - un remplissage coloré proportionnel au niveau (vert / orange / rouge)
 *   - le pourcentage affiché en texte en dessous
 *
 * La couleur du contour et du texte est personnalisable via couleurElement
 * (hérité de ElementMontre). La couleur du remplissage reste sémantique
 * (vert = plein, orange = moyen, rouge = critique) car elle porte une information.
 *
 * Format de sauvegarde : "batterie,posX,posY,niveau,R,G,B"
 */
public class Batterie extends ElementMontre {

    /** Niveau de charge entre 0 (vide) et 100 (plein). */
    private int niveau;

    /**
     * Crée un indicateur de batterie à la position donnée.
     * Le niveau initial est de 75%.
     *
     * @param posX décalage X par rapport au centre du cadran
     * @param posY décalage Y par rapport au centre du cadran
     */
    public Batterie(int posX, int posY) {
        super("batterie", posX, posY);
        this.niveau = 75;
    }

    /**
     * Dessine l'indicateur de batterie :
     *  1. Le contour rectangulaire (couleurElement)
     *  2. La borne positive à droite (couleurElement)
     *  3. Le remplissage coloré selon le niveau
     *  4. Le texte du pourcentage en dessous
     */
    @Override
    public void dessiner(Graphics2D g2, int centreX, int centreY, int rayon, Montre montre) {
        if (!visible) return;

        int x = centreX + posX;
        int y = centreY + posY;

        int largeur = 28; // largeur totale du rectangle de la batterie
        int hauteur = 13; // hauteur du rectangle de la batterie

        // --- Contour de la batterie (couleur personnalisable) ---
        g2.setColor(couleurElement);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRect(x - largeur / 2, y - hauteur / 2, largeur, hauteur);

        // --- Borne positive (petit rectangle à droite) ---
        g2.fillRect(x + largeur / 2, y - hauteur / 4, 3, hauteur / 2);

        // --- Remplissage sémantique selon le niveau ---
        Color couleurNiveau;
        if (niveau > 50)       couleurNiveau = new Color(50, 200, 50);   // vert
        else if (niveau > 20)  couleurNiveau = new Color(230, 140, 0);   // orange
        else                   couleurNiveau = new Color(200, 40, 40);    // rouge critique

        int largeurRemplie = (int) ((largeur - 2) * niveau / 100.0);
        g2.setColor(couleurNiveau);
        g2.fillRect(x - largeur / 2 + 1, y - hauteur / 2 + 1, largeurRemplie, hauteur - 2);

        // --- Texte du pourcentage en dessous (couleur personnalisable) ---
        g2.setColor(couleurElement);
        g2.setFont(new Font("Arial", Font.PLAIN, 9));
        FontMetrics fm = g2.getFontMetrics();
        String texte = niveau + "%";
        g2.drawString(texte, x - fm.stringWidth(texte) / 2, y + hauteur / 2 + 11);
    }

    /**
     * Sérialise cet élément pour la sauvegarde.
     * Format : "batterie,posX,posY,niveau,R,G,B"
     */
    @Override
    public String versTexte() {
        return "batterie," + posX + "," + posY + "," + niveau + "," + couleurEnTexte();
    }

    /** @return le niveau de charge actuel (0–100) */
    public int getNiveau() { return niveau; }

    /** @param niveau nouveau niveau de charge (0–100) */
    public void setNiveau(int niveau) { this.niveau = niveau; }
}
