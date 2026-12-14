import java.awt.*;
import java.time.LocalDate; // recuperation de la date du jour 
import java.time.format.DateTimeFormatter;
import java.util.Locale; //pour afficher le mois en français si besoin

/**
 * Élément optionnel : affichage de la date du jour.
 *
 * Trois formats sont disponibles, sélectionnables par l'utilisateur :
 *   - FORMAT_COURT   : "23/04"
 *   - FORMAT_LONG    : "23/04/2025"
 *   - FORMAT_LETTRES : "23 avr. 2025"
 *
 * La couleur du texte est personnalisable via couleurElement.
 *
 * Note sur le mode heure manuelle :
 *   La date affichée est toujours la date réelle du jour (LocalDate.now()),
 *   car la classe Montre ne gère pas de "jour simulé". Pour une simulation
 *   de courte durée, c'est cohérent et suffisant au niveau L2.
 *
 * Format de sauvegarde : "date,posX,posY,format,R,G,B"
 */
public class DateElement extends ElementMontre {

	// contantes :
    /** Format court : "JJ/MM" (ex : "23/04"). */
    public static final String FORMAT_COURT   = "dd/MM";

    /** Format long avec année : "JJ/MM/AAAA" (ex : "23/04/2025"). */
    public static final String FORMAT_LONG    = "dd/MM/yyyy";

    /** Format littéral en français : "JJ MMM AAAA" (ex : "23 avr. 2025"). */
    public static final String FORMAT_LETTRES = "d MMM yyyy";

    /** Format actuellement sélectionné (l'une des constantes ci-dessus). */
    private String format;

    /**
     * Crée un affichage de date à la position donnée.
     * Le format initial est FORMAT_COURT.
     *
     * @param posX décalage X par rapport au centre du cadran
     * @param posY décalage Y par rapport au centre du cadran
     */
    public DateElement(int posX, int posY) {
        super("date", posX, posY);
        this.format = FORMAT_COURT;
    }

    /**
     * Dessine la date du jour formatée, centrée sur la position de l'élément.
     * Utilise LocalDate.now() (date réelle) dans tous les modes.
     */
    @Override
    public void dessiner(Graphics2D g2, int centreX, int centreY, int rayon, Montre montre) {
        if (!visible) return;

        int x = centreX + posX;
        int y = centreY + posY;

        // Formatage de la date selon le format choisi, en français
        LocalDate today = LocalDate.now();
        DateTimeFormatter formateur = DateTimeFormatter.ofPattern(format, Locale.FRENCH);
        String dateTexte = today.format(formateur);

        g2.setColor(couleurElement);
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();

        // Centrage horizontal du texte sur la position
        g2.drawString(dateTexte, x - fm.stringWidth(dateTexte) / 2, y);
    }

    /**
     * Sérialise cet élément pour la sauvegarde.
     * Format : "date,posX,posY,format,R,G,B"
     */
    @Override
    public String versTexte() {
        return "date," + posX + "," + posY + "," + format + "," + couleurEnTexte();
    }

    /** @return le format de date actuellement sélectionné */
    public String getFormat() { return format; }

    /** @param f nouveau format (utiliser les constantes FORMAT_*) */
    public void setFormat(String f) { this.format = f; }
}
