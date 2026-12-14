import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Classe abstraite représentant un élément optionnel affichable sur la montre.
 *
 * PRINCIPE D'EXTENSIBILITÉ (héritage + abstraction) :
 * Pour ajouter un nouvel élément (ex : podomètre, météo…), il suffit de :
 *   1. Créer une nouvelle classe qui étend ElementMontre
 *   2. Implémenter les deux méthodes abstraites : dessiner() et versTexte()
 *   3. L'enregistrer dans RegistreElements pour la sauvegarde/chargement
 * Aucune autre classe existante n'a besoin d'être modifiée.
 *
 * Chaque élément possède :
 *   - un nom unique (identifiant textuel)
 *   - une visibilité (peut être masqué sans être supprimé)
 *   - une position (décalage X/Y par rapport au centre du cadran)
 *   - une couleur personnalisable
 */
public abstract class ElementMontre {

    /** Identifiant textuel unique de l'élément (ex : "batterie", "date"). */
    protected String nom;

    /** Si false, l'élément n'est pas dessiné mais reste en mémoire. */
    protected boolean visible;

    /** Décalage horizontal par rapport au centre du cadran (en pixels). */
    protected int posX;

    /** Décalage vertical par rapport au centre du cadran (en pixels). */
    protected int posY;

    /** Couleur principale de cet élément, personnalisable par l'utilisateur. */
    protected Color couleurElement;

    /**
     * Constructeur commun à tous les éléments.
     *
     * @param nom  identifiant unique de l'élément
     * @param posX décalage X initial par rapport au centre
     * @param posY décalage Y initial par rapport au centre
     */
    public ElementMontre(String nom, int posX, int posY) {
        this.nom            = nom;
        this.posX           = posX;
        this.posY           = posY;
        this.visible        = true;
        this.couleurElement = Color.WHITE; //blanche par def 
    }

    /* Dessine l'élément sur le cadran.
     * Chaque sous-classe définit son propre rendu graphique.
   
     * @param g2      contexte graphique 2D (antialiasing déjà activé)
     * @param centreX coordonnée X du centre du cadran
     * @param centreY coordonnée Y du centre du cadran
     * @param rayon   rayon du cadran en pixels
     * @param montre  référence à la montre (pour accéder à l'heure, au mode, etc */
    public abstract void dessiner(Graphics2D g2, int centreX, int centreY, int rayon, Montre montre);

    /* Sérialise l'élément en une ligne de texte pour la sauvegarde fichier.
     * Format attendu : "type,posX,posY,[données spécifiques],R,G,B"
     * Exemple batterie : "batterie,0,35,75,255,255,255"
     */	 
    public abstract String versTexte(); //impose à chaque sous-classe de définir son propre format de sauvegarde.

    /* Méthode utilitaire utilisée par versTexte() dans les sous-classes.
     * Retourne la couleur de l'élément sous la forme "R,G,B".
     
     * @return chaîne de caractères représentant la couleur */
	 
    protected String couleurEnTexte() {
        return couleurElement.getRed() + "," + couleurElement.getGreen() + "," + couleurElement.getBlue();
    }

    // --- Getters et setters ---

    /** @return le nom/identifiant de cet élément */
    public String getNom() { return nom; }

    /** @return true si l'élément est visible à l'écran */
    public boolean isVisible() { return visible; }

    /** @param visible true pour afficher, false pour masquer */
    public void setVisible(boolean visible) { this.visible = visible; }

    /** @return le décalage horizontal par rapport au centre */
    public int getPosX() { return posX; }

    /** @param posX nouveau décalage horizontal */
    public void setPosX(int posX) { this.posX = posX; }

    /** @return le décalage vertical par rapport au centre */
    public int getPosY() { return posY; }

    /** @param posY nouveau décalage vertical */
    public void setPosY(int posY) { this.posY = posY; }

    /** @return la couleur personnalisable de cet élément */
    public Color getCouleurElement() { return couleurElement; }

    /** @param couleur nouvelle couleur pour cet élément */
    public void setCouleurElement(Color couleur) { this.couleurElement = couleur; }
}
