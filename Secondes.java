import java.awt.*;
import java.awt.geom.*; // formes geometriques

/**
 * Élément optionnel : affichage des secondes, avec trois modes visuels.
 *
 * MODE_TROTTEUSE  : aiguille fine qui tourne autour du centre principal
 *                   (masquée automatiquement en mode d'affichage numérique)
 *
 * MODE_NUMERIQUE  : texte ":SS" positionnable librement sur le cadran,
 *                   visible dans les modes analogique et numérique
 *
 * MODE_MINI_CADRAN : sous-cadran circulaire complet (comme sur une vraie montre
 *                    chronographe) avec graduations, aiguille propre, et valeur
 *                    numérique. Visible dans tous les modes d'affichage.
 *
 * La couleur est personnalisable via couleurElement (hérité de ElementMontre).
 *
 * Format de sauvegarde : "secondes,posX,posY,mode,R,G,B"
 */
public class Secondes extends ElementMontre {

    /** Identifiant du mode trotteuse (aiguille autour du centre). */
    public static final String MODE_TROTTEUSE   = "trotteuse";

    /** Identifiant du mode numérique (texte ":SS"). */
    public static final String MODE_NUMERIQUE   = "numerique";

    /** Identifiant du mode mini-cadran (sous-cadran circulaire). */
    public static final String MODE_MINI_CADRAN = "miniCadran";

    /** Mode d'affichage courant. */
    private String mode;

    /**
     * Crée un affichage des secondes à la position donnée.
     * Mode initial : trotteuse, couleur rouge.
     *
     * @param posX décalage X par rapport au centre du cadran
     * @param posY décalage Y par rapport au centre du cadran
     */
    public Secondes(int posX, int posY) {
        super("secondes", posX, posY);
        this.mode           = MODE_TROTTEUSE;
        this.couleurElement = new Color(210, 50, 50); // rouge par défaut
    }

    /**
     * Délègue le dessin au mode actuellement sélectionné.
     * Note : le filtrage de la trotteuse en mode numérique est géré
     * par PanneauMontre (avant l'appel à cette méthode).
     */
    @Override
    public void dessiner(Graphics2D g2, int centreX, int centreY, int rayon, Montre montre) {
        if (!visible) return;

        int[] heure    = montre.getHeureCourante();
        int   secondes = heure[2];

        if (mode.equals(MODE_TROTTEUSE)) {
            dessinerTrotteuse(g2, centreX, centreY, rayon, secondes);
        } else if (mode.equals(MODE_MINI_CADRAN)) {
            dessinerMiniCadran(g2, centreX, centreY, rayon, secondes);
        } else {
            // MODE_NUMERIQUE
            dessinerNumerique(g2, centreX, centreY, rayon, secondes, montre);
        }
    }

    /**
     * Mode trotteuse : aiguille fine partant du centre, avec un petit retour
     * arrière pour l'esthétique des montres mécaniques.
     *
     * @param cx       centre X du cadran principal
     * @param cy       centre Y du cadran principal
     * @param rayon    rayon du cadran principal
     * @param secondes valeur des secondes (0–59)
     */
    private void dessinerTrotteuse(Graphics2D g2, int cx, int cy, int rayon, int secondes) {
        double angle    = Math.toRadians((secondes * 6.0) - 90); // 6° par seconde
        int    longueur = (int) (rayon * 0.82);

        // Extrémité avant de l'aiguille
        int x2   = (int) (cx + longueur * Math.cos(angle));
        int y2   = (int) (cy + longueur * Math.sin(angle));
        // Extrémité arrière (contrepoids)
        int xArr = (int) (cx - (rayon * 0.15) * Math.cos(angle));
        int yArr = (int) (cy - (rayon * 0.15) * Math.sin(angle));

        g2.setColor(couleurElement);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(xArr, yArr, x2, y2);

        // Pivot central de la trotteuse
        g2.fillOval(cx - 4, cy - 4, 8, 8);
    }

    /**
     * Mode mini-cadran : sous-cadran circulaire complet avec :
     *  - fond semi-transparent
     *  - 12 graduations (les 0/15/30/45 plus longues)
     *  - aiguille avec contrepoids
     *  - point central blanc
     *  - valeur numérique en bas du cadran
     *
     * La position est pilotée par posX / posY (indépendante du centre).
     *
     * @param centreX  centre X du cadran principal (non utilisé directement)
     * @param centreY  centre Y du cadran principal (non utilisé directement)
     * @param rayon    rayon du cadran principal (détermine la taille du sous-cadran)
     * @param secondes valeur des secondes (0–59)
     */
    private void dessinerMiniCadran(Graphics2D g2, int centreX, int centreY, int rayon, int secondes) {
        // Position du centre du mini-cadran
        int cx = centreX + posX;
        int cy = centreY + posY;

        // Rayon du mini-cadran : 1/5 du rayon principal, minimum 18px
        int r = Math.max(18, rayon / 5);

        // --- Fond semi-transparent ---
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

        // --- Contour du mini-cadran (couleurElement) ---
        g2.setColor(couleurElement);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

        // --- Graduations : 12 tirets (toutes les 5 secondes) ---
        for (int i = 0; i < 60; i += 5) {
            double a   = Math.toRadians(i * 6.0 - 90); // 6° par graduation
            boolean maj = (i % 15 == 0); // tiret long aux 0, 15, 30, 45 secondes
            int r1 = (int) (r * (maj ? 0.70 : 0.80)); // début du tiret (côté centre)
            int r2 = (int) (r * 0.92);                  // fin du tiret (côté bord)
            g2.setStroke(new BasicStroke(maj ? 1.5f : 0.8f));
            g2.drawLine(
                (int)(cx + r1 * Math.cos(a)), (int)(cy + r1 * Math.sin(a)),
                (int)(cx + r2 * Math.cos(a)), (int)(cy + r2 * Math.sin(a))
            );
        }

        // --- Aiguille des secondes avec contrepoids ---
        double angle    = Math.toRadians((secondes * 6.0) - 90);
        int    longueur = (int) (r * 0.72); // longueur avant
        int    retour   = (int) (r * 0.18); // longueur contrepoids
        g2.setColor(couleurElement);
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(
            (int)(cx - retour  * Math.cos(angle)), (int)(cy - retour  * Math.sin(angle)),
            (int)(cx + longueur * Math.cos(angle)), (int)(cy + longueur * Math.sin(angle))
        );

        // --- Pivot central blanc ---
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - 2, cy - 2, 4, 4);

        // --- Valeur numérique en bas du mini-cadran ---
        int taillePolice = Math.max(8, r / 3);
        g2.setFont(new Font("Monospaced", Font.BOLD, taillePolice));
        g2.setColor(couleurElement);
        String txt = String.format("%02d", secondes);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(txt, cx - fm.stringWidth(txt) / 2, cy + (int)(r * 0.60));
    }

    /**
     * Mode numérique : affiche le texte ":SS" centré sur la position de l'élément.
     * La taille de la police s'adapte au mode d'affichage principal (analogique/numérique).
     *
     * @param centreX  centre X du cadran
     * @param centreY  centre Y du cadran
     * @param rayon    rayon du cadran
     * @param secondes valeur des secondes (0–59)
     * @param montre   référence pour connaître le mode d'affichage
     */
    private void dessinerNumerique(Graphics2D g2, int centreX, int centreY, int rayon,
                                   int secondes, Montre montre) {
        String texte = String.format(":%02d", secondes);

        // Police plus grande en mode numérique pour s'harmoniser avec HH:MM
        boolean modeNumerique = montre.getModeAffichage().equals(Montre.MODE_NUMERIQUE);
        int taillePolice = modeNumerique ? rayon / 5 + 4 : 12;
        int stylePolice  = modeNumerique ? Font.BOLD : Font.PLAIN;

        g2.setFont(new Font("Monospaced", stylePolice, taillePolice));
        FontMetrics fm = g2.getFontMetrics();

        int x = centreX + posX;
        int y = centreY + posY;

        g2.setColor(couleurElement);
        g2.drawString(texte, x - fm.stringWidth(texte) / 2, y);
    }

    /**
     * Sérialise cet élément pour la sauvegarde.
     * Format : "secondes,posX,posY,mode,R,G,B"
     */
    @Override
    public String versTexte() {
        return "secondes," + posX + "," + posY + "," + mode + "," + couleurEnTexte();
    }

    /** @return le mode d'affichage courant (MODE_TROTTEUSE, MODE_NUMERIQUE, MODE_MINI_CADRAN) */
    public String getMode() { return mode; }

    /** @param mode nouveau mode d'affichage */
    public void setMode(String mode) { this.mode = mode; }
}
