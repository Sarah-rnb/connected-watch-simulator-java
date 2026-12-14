import java.awt.*;

/* Cette classe représente l'affichage de la température sur la montre.
 * Elle hérite de ElementMontre et ajoute une valeur numérique
 * ainsi qu'une unité d'affichage.*/
 
public class Temperature extends ElementMontre {

    /** Valeur de la température (ex : 22.5). */
    private double valeur;

    /** Unité d'affichage : "°C" ou "°F". */
    private String unite;

    /*Crée un indicateur de température à la position donnée.
     * Valeur initiale : 22.5°C, couleur bleu clair */
    public Temperature(int posX, int posY) {
        super("temperature", posX, posY);
        this.valeur          = 22.5;
        this.unite           = "°C";
        this.couleurElement  = new Color(100, 180, 255); // bleu clair par défaut
    }

    /**
     * Dessine la valeur de température centrée sur la position de l'élément.
     * Affichage : "22.5°C" (une décimale).
     */
    @Override
    public void dessiner(Graphics2D g2, int centreX, int centreY, int rayon, Montre montre) {
        if (!visible) return;

        int x = centreX + posX;
        int y = centreY + posY;

        g2.setColor(couleurElement);
        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        String texte = String.format("%.1f%s", valeur, unite);
        FontMetrics fm = g2.getFontMetrics();

        // Centrage horizontal du texte sur la position
        g2.drawString(texte, x - fm.stringWidth(texte) / 2, y);
    }

    /**
     * Sérialise cet élément pour la sauvegarde.
     * Format : "temperature,posX,posY,valeur,unite,R,G,B"
     */
    @Override
    public String versTexte() {
        return "temperature," + posX + "," + posY + "," + valeur + "," + unite + "," + couleurEnTexte();
    }

    /** @return la valeur de température */
    public double getValeur() { return valeur; }

    /** @param valeur nouvelle valeur de température */
    public void setValeur(double valeur) { this.valeur = valeur; }

    /** @return l'unité de température ("°C" ou "°F") */
    public String getUnite() { return unite; }

    /** @param unite nouvelle unité ("°C" ou "°F") */
    public void setUnite(String unite) { this.unite = unite; }
}
