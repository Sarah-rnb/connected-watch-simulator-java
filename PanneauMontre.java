import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage; //affichage de l'image de fond

/**
 * Composant graphique qui dessine le cadran complet de la montre.
 *
 * Ce panneau est purement visuel (Vue dans le patron MVC). Il lit l'état
 * depuis la Montre (Modèle) et ne modifie jamais les données.
 *
 * CONTENU DESSINÉ :
 *  1. Le boîtier (forme, fond couleur/dégradé/image, contour)
 *  2. Le cadran selon le mode :
 *     - Analogique : marqueurs horaires + aiguilles heures/minutes
 *     - Numérique  : texte "HH:MM" centré
 *  3. Les éléments optionnels (liste polymorphique via ElementMontre.dessiner())
 *
 * TAILLE DYNAMIQUE :
 * La taille préférée du panneau est recalculée via mettreAJourTaille()
 * à chaque modification du boîtier. Le JScrollPane parent gère les barres
 * de défilement si le cadran dépasse la zone visible.
 */
public class PanneauMontre extends JPanel {

    /** Modèle de la montre à afficher. */
    private Montre montre;

    /**
     * Crée le panneau graphique associé à une montre.
     * La taille préférée est calculée immédiatement.
     *
     * @param montre le modèle à afficher
     */
    public PanneauMontre(Montre montre) {
        this.montre = montre;
        mettreAJourTaille();
        this.setBackground(new Color(35, 35, 35));
    }

    /**
     * Recalcule la taille préférée du panneau selon tailleBoitier.
     * Ajoute une marge de 60px (30 de chaque côté) pour que le cadran
     * ne soit pas coupé au bord.
     * Appelle revalidate() pour que le JScrollPane parent s'adapte.
     */
    public void mettreAJourTaille() {
        int t = montre.getTailleBoitier();
        this.setPreferredSize(new Dimension(t + 60, t + 60));
        revalidate();
    }

    /**
     * Méthode de rendu principal, appelée automatiquement par Swing
     * (via repaint() ou lors d'un redimensionnement).
     *
     * Ordre de dessin : boîtier → cadran → éléments optionnels.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Activation de l'antialiasing pour un rendu lisse
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int centreX = getWidth()  / 2;
        int centreY = getHeight() / 2;
        int rayon   = montre.getTailleBoitier() / 2;

        dessinerBoitier(g2, centreX, centreY, rayon);

        boolean modeNumerique = montre.getModeAffichage().equals(Montre.MODE_NUMERIQUE);

        if (modeNumerique) {
            dessinerCadranNumerique(g2, centreX, centreY, rayon);
        } else {
            dessinerCadranAnalogique(g2, centreX, centreY, rayon);
        }

        // Éléments optionnels — dessin polymorphique via ElementMontre.dessiner()
        for (ElementMontre elem : montre.getElements()) {
            if (!elem.isVisible()) continue;

            // Cas particulier : la trotteuse est masquée en mode numérique
            // (le mini-cadran et le mode numérique des secondes restent visibles)
            if (modeNumerique && elem.getNom().equals("secondes")) {
                Secondes sec = (Secondes) elem;
                if (sec.getMode().equals(Secondes.MODE_TROTTEUSE)) {
                    continue; // on passe à l'élément suivant
                }
            }

            elem.dessiner(g2, centreX, centreY, rayon, montre);
        }
    }

    /**
     * Dessine le boîtier de la montre : fond + contour.
     * Le fond peut être : une image, un dégradé ou une couleur unie.
     *
     * @param g2    contexte graphique
     * @param cx    centre X
     * @param cy    centre Y
     * @param rayon rayon du boîtier
     */
    private void dessinerBoitier(Graphics2D g2, int cx, int cy, int rayon) {
        Shape forme;
        // Choix de la forme : cercle parfait ou rectangle arrondi
        if (montre.getFormeBoitier().equals(Montre.FORME_RONDE)) {
            forme = new Ellipse2D.Double(cx - rayon, cy - rayon, rayon * 2, rayon * 2);
        } else {
            forme = new RoundRectangle2D.Double(cx - rayon, cy - rayon, rayon * 2, rayon * 2, 25, 25);
        }

        // Remplissage du fond (image > dégradé > couleur unie)
        if (montre.isImageFondActive() && montre.getImageFond() != null) {
            // Image de fond : mise à l'échelle pour couvrir tout le cadran (cover)
            Shape ancienClip = g2.getClip();
            g2.clip(forme); // on découpe l'image selon la forme du boîtier
            BufferedImage img = montre.getImageFond();
            int diam  = rayon * 2;
            double scale = Math.max((double) diam / img.getWidth(), (double) diam / img.getHeight());
            int lw   = (int) (img.getWidth()  * scale);
            int lh   = (int) (img.getHeight() * scale);
            int offX = cx - rayon - (lw - diam) / 2;
            int offY = cy - rayon - (lh - diam) / 2;
            g2.drawImage(img, offX, offY, lw, lh, null);
            g2.setClip(ancienClip); // restauration du clip
        } else if (montre.isDegrade()) {
            // Dégradé diagonal de couleurFond vers couleurDegrade2
            GradientPaint grad = new GradientPaint(
                cx - rayon, cy - rayon, montre.getCouleurFond(),
                cx + rayon, cy + rayon, montre.getCouleurDegrade2()
            );
            g2.setPaint(grad);
            g2.fill(forme);
        } else {
            // Couleur unie
            g2.setColor(montre.getCouleurFond());
            g2.fill(forme);
        }

        // Contour principal (épaisseur 5px)
        g2.setColor(montre.getCouleurContour());
        g2.setStroke(new BasicStroke(5f));
        g2.draw(forme);

        // Contour intérieur plus fin pour l'effet de profondeur (biseauté)
        g2.setColor(montre.getCouleurContour().darker());
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(forme);
    }

    /**
     * Dessine le cadran analogique : marqueurs horaires et aiguilles.
     * La taille des aiguilles est pilotée par montre.getTailleAiguilles() (en %).
     *
     * @param g2    contexte graphique
     * @param cx    centre X
     * @param cy    centre Y
     * @param rayon rayon du cadran
     */
    private void dessinerCadranAnalogique(Graphics2D g2, int cx, int cy, int rayon) {
        int[] heure = montre.getHeureCourante();
        int h = heure[0] % 12; // heures en base 12 pour l'analogique
        int m = heure[1];
        int s = heure[2];

        Color couleur = montre.getCouleurAiguilles();

        // --- Marqueurs horaires (12 tirets : 4 grands tous les 3 heures) ---
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30.0 - 90); // 30° par heure, 12h en haut
            int r1 = (int) (rayon * 0.83);
            int r2 = (int) (rayon * 0.93);
            g2.setColor(couleur);
            g2.setStroke(new BasicStroke(i % 3 == 0 ? 3f : 1.5f)); // tirets des heures 3/6/9/12 plus épais
            g2.drawLine(
                (int)(cx + r1 * Math.cos(angle)), (int)(cy + r1 * Math.sin(angle)),
                (int)(cx + r2 * Math.cos(angle)), (int)(cy + r2 * Math.sin(angle))
            );
        }

        // Facteur d'échelle des aiguilles (100% = normal, 50% = moitié, 200% = double)
        double facteurTaille = montre.getTailleAiguilles() / 100.0;

        // --- Aiguille des heures ---
        double angleH   = Math.toRadians((h * 30.0 + m * 0.5) - 90); // avance de 0.5° par minute
        int    longueurH = (int) (rayon * 0.52 * facteurTaille);
        float  epaissH   = (float) Math.max(1.0, 5.0 * facteurTaille);
        g2.setColor(couleur);
        g2.setStroke(new BasicStroke(epaissH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx, cy,
            (int)(cx + longueurH * Math.cos(angleH)),
            (int)(cy + longueurH * Math.sin(angleH)));

        // --- Aiguille des minutes ---
        double angleM    = Math.toRadians((m * 6.0 + s * 0.1) - 90); // avance de 0.1° par seconde
        int    longueurM = (int) (rayon * 0.72 * facteurTaille);
        float  epaissM   = (float) Math.max(1.0, 3.0 * facteurTaille);
        g2.setStroke(new BasicStroke(epaissM, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx, cy,
            (int)(cx + longueurM * Math.cos(angleM)),
            (int)(cy + longueurM * Math.sin(angleM)));

        // --- Pivot central ---
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - 5, cy - 5, 10, 10);
    }

    /**
     * Dessine le cadran numérique : affiche "HH:MM" centré.
     * La police et la taille sont lues depuis la Montre.
     * Si taillePoliceNumerique == 0, une taille automatique est calculée.
     *
     * @param g2    contexte graphique
     * @param cx    centre X
     * @param cy    centre Y
     * @param rayon rayon du cadran
     */
    private void dessinerCadranNumerique(Graphics2D g2, int cx, int cy, int rayon) {
        int[] heure   = montre.getHeureCourante();
        String texteH = String.format("%02d:%02d", heure[0], heure[1]);

        String police = montre.getPoliceNumerique();
        int    taille = montre.getTaillePoliceNumerique();
        if (taille <= 0) {
            taille = rayon / 3 + 5; // taille automatique proportionnelle au rayon
        }

        g2.setFont(new Font(police, Font.BOLD, taille));
        g2.setColor(montre.getCouleurTexte());
        FontMetrics fm = g2.getFontMetrics();

        // Centrage horizontal et vertical approximatif
        int largeur = fm.stringWidth(texteH);
        g2.drawString(texteH, cx - largeur / 2, cy + fm.getAscent() / 3);
    }

    /**
     * Remplace la montre courante et recalcule la taille du panneau.
     * Appelé par FenetreApplication.remplacerMontre() après un chargement.
     *
     * @param montre nouvelle montre à afficher
     */
    public void setMontre(Montre montre) {
        this.montre = montre;
        mettreAJourTaille();
    }

    /** @return la montre actuellement affichée */
    public Montre getMontre() { return montre; }
}
