import java.awt.Color;
import java.awt.image.BufferedImage;
import java.time.LocalTime;
import java.util.ArrayList; //les elems optionnels

/*  Une classe metier qui stocke les donnees Fonctionnalités gérées :
 *   - Forme du boîtier : ronde ou carrée
 *   - Couleurs : fond, dégradé, aiguilles, contour, texte
 *   - Image de fond personnalisée
 *   - Mode d'affichage : analogique ou numérique
 *   - Police et taille du texte numérique
 *   - Taille du boîtier (en pixels)
 *   - Taille des aiguilles (en % de la taille normale)
 *   - Heure : système (temps réel) ou manuelle (simulée)
 *   - Liste extensible d'éléments optionnels (ElementMontre)
 */
public class Montre {
	// constantes
    /** Identifiant de la forme de boîtier ronde. */
    public static final String FORME_RONDE    = "ronde";

    /** Identifiant de la forme de boîtier carrée (à coins arrondis). */
    public static final String FORME_CARREE   = "carree";

    /** Identifiant du mode d'affichage analogique (aiguilles). */
    public static final String MODE_ANALOGIQUE = "analogique";

    /** Identifiant du mode d'affichage numérique (HH:MM). */
    public static final String MODE_NUMERIQUE  = "numerique";

    // --- Apparence du boîtier ---

    /** Forme du boîtier : FORME_RONDE ou FORME_CARREE. */
    private String formeBoitier;

    /** Couleur de fond du cadran (utilisée si pas de dégradé ni d'image). */
    private Color couleurFond;

    /** True si le fond utilise un dégradé entre couleurFond et couleurDegrade2. */
    private boolean degrade;

    /** Deuxième couleur du dégradé (utilisée si degrade == true). */
    private Color couleurDegrade2;

    /** Couleur des aiguilles heures et minutes (et des marqueurs). */
    private Color couleurAiguilles;

    /** Couleur du contour/bordure du boîtier. */
    private Color couleurContour;

    /** Couleur du texte HH:MM en mode numérique. */
    private Color couleurTexte;

    /** Taille du boîtier en pixels (diamètre). Valeur entre 150 et 500. */
    private int tailleBoitier;

    /**
     * Taille des aiguilles exprimée en pourcentage de la taille normale.
     * 100 = taille normale, 50 = moitié, 200 = double.
     */
    private int tailleAiguilles;

    // --- Image de fond ---

    /** Image bitmap utilisée comme fond de cadran (peut être null). */
    private BufferedImage imageFond;

    /** True si l'image de fond est active (sinon couleur/dégradé utilisé). */
    private boolean imageFondActive;

    /**
     * Chemin absolu vers le fichier image de fond sur le disque.
     * Sauvegardé dans le fichier .properties pour pouvoir recharger l'image.
     * Vide si aucune image n'a été sélectionnée.
     */
    private String cheminImageFond;

    // --- Mode d'affichage ---

    /** Mode d'affichage courant : MODE_ANALOGIQUE ou MODE_NUMERIQUE. */
    private String modeAffichage;

    /** Nom de la police utilisée pour l'affichage numérique HH:MM. */
    private String policeNumerique;

    /**
     * Taille de la police pour l'affichage numérique, en points.
     * Si 0, la taille est calculée automatiquement selon le rayon du cadran.
     */
    private int taillePoliceNumerique;

    // --- Gestion de l'heure ---

    /**
     * True : l'heure est simulée (heureFixee/minuteFixee/secondeFixee).
     * False : l'heure est lue depuis l'horloge système.
     */
    private boolean heureManuelle;

    /** Heure simulée (0–23), avance seconde par seconde via avancerUneSeconde(). */
    private int heureFixee;

    /** Minutes simulées (0–59). */
    private int minuteFixee;

    /** Secondes simulées (0–59). */
    private int secondeFixee;

    // --- Éléments optionnels ---

    /**
     * Liste des éléments optionnels affichés sur la montre
     * (Batterie, RythmeCardiaque, DateElement, Secondes, Temperature…).
     * Utilise le polymorphisme : chaque élément sait se dessiner via dessiner().
     */
    private ArrayList<ElementMontre> elements;

    // Constructeur

    /**
     * Crée une montre avec des valeurs par défaut raisonnables.
     * L'heure manuelle est initialisée à l'heure système courante.
     */
    public Montre() {
        this.formeBoitier          = FORME_RONDE;
        this.couleurFond           = new Color(10, 20, 60);   // bleu nuit
        this.degrade               = false;
        this.couleurDegrade2       = Color.BLACK;
        this.couleurAiguilles      = Color.WHITE;
        this.couleurContour        = new Color(170, 170, 170); // gris clair
        this.couleurTexte          = Color.WHITE;
        this.tailleBoitier         = 300;  // pixels
        this.tailleAiguilles       = 100;  // 100% = taille normale
        this.imageFond             = null;
        this.imageFondActive       = false;
        this.cheminImageFond       = "";
        this.modeAffichage         = MODE_ANALOGIQUE;
        this.policeNumerique       = "Monospaced";
        this.taillePoliceNumerique = 0;    // 0 = calcul automatique
        this.heureManuelle         = false;
        // Initialiser l'heure simulée à l'heure système actuelle
        LocalTime now = LocalTime.now();
        this.heureFixee            = now.getHour();
        this.minuteFixee           = now.getMinute();
        this.secondeFixee          = now.getSecond();
        this.elements              = new ArrayList<ElementMontre>();
    }

    // Méthodes métier

    /* Retourne l'heure courante sous la forme [heures, minutes, secondes].
     *
     * En mode système  : lit l'heure réelle de la machine.
     * En mode manuel   : retourne les valeurs heureFixee/minuteFixee/secondeFixee,
     *                    qui avancent via avancerUneSeconde().
     *
     * @return tableau de 3 entiers : [h, m, s] */
    public int[] getHeureCourante() {
        if (heureManuelle) {
            return new int[]{heureFixee, minuteFixee, secondeFixee};
        }
        LocalTime t = LocalTime.now();
        return new int[]{t.getHour(), t.getMinute(), t.getSecond()};
    }

    /* Avance l'heure simulée d'une seconde, avec gestion des débordements
     * (60s → 1min, 60min → 1h, 24h → 0h).
     * N'a aucun effet si la montre est en mode heure système.*/
	 
    public void avancerUneSeconde() {
        if (!heureManuelle) return;
        secondeFixee++;
        if (secondeFixee >= 60) {
            secondeFixee = 0;
            minuteFixee++;
            if (minuteFixee >= 60) {
                minuteFixee = 0;
                heureFixee = (heureFixee + 1) % 24;
            }
        }
    }

    /*Ajoute un élément optionnel à la liste de la montre.
     * @param e l'élément à ajouter (Batterie, DateElement, etc.)*/
    public void ajouterElement(ElementMontre e) {
        elements.add(e);
    }

    /*Recherche un élément par son nom dans la liste.
     * @param nom le nom de l'élément recherché (ex : "batterie")
     * @return l'élément trouvé, ou null si aucun élément ne porte ce nom*/
    public ElementMontre getElement(String nom) {
        for (ElementMontre e : elements) {
            if (e.getNom().equals(nom)) return e;
        }
        return null;
    }

    // Getters et setters

    public String getFormeBoitier()              { return formeBoitier; }
    public void   setFormeBoitier(String v)      { this.formeBoitier = v; }

    public Color getCouleurFond()                { return couleurFond; }
    public void  setCouleurFond(Color v)         { this.couleurFond = v; }

    public boolean isDegrade()                   { return degrade; }
    public void    setDegrade(boolean v)         { this.degrade = v; }

    public Color getCouleurDegrade2()            { return couleurDegrade2; }
    public void  setCouleurDegrade2(Color v)     { this.couleurDegrade2 = v; }

    public Color getCouleurAiguilles()           { return couleurAiguilles; }
    public void  setCouleurAiguilles(Color v)    { this.couleurAiguilles = v; }

    public Color getCouleurContour()             { return couleurContour; }
    public void  setCouleurContour(Color v)      { this.couleurContour = v; }

    public Color getCouleurTexte()               { return couleurTexte; }
    public void  setCouleurTexte(Color v)        { this.couleurTexte = v; }

    public int  getTailleBoitier()               { return tailleBoitier; }
    public void setTailleBoitier(int v)          { this.tailleBoitier = v; }

    public int  getTailleAiguilles()             { return tailleAiguilles; }
    public void setTailleAiguilles(int v)        { this.tailleAiguilles = v; }

    public BufferedImage getImageFond()          { return imageFond; }
    public void          setImageFond(BufferedImage v) { this.imageFond = v; }

    public boolean isImageFondActive()           { return imageFondActive; }
    public void    setImageFondActive(boolean v) { this.imageFondActive = v; }

    public String getCheminImageFond()           { return cheminImageFond; }
    public void   setCheminImageFond(String v)   { this.cheminImageFond = v; }

    public String getModeAffichage()             { return modeAffichage; }
    public void   setModeAffichage(String v)     { this.modeAffichage = v; }

    public String getPoliceNumerique()           { return policeNumerique; }
    public void   setPoliceNumerique(String v)   { this.policeNumerique = v; }

    public int  getTaillePoliceNumerique()       { return taillePoliceNumerique; }
    public void setTaillePoliceNumerique(int v)  { this.taillePoliceNumerique = v; }

    public boolean isHeureManuelle()             { return heureManuelle; }
    public void    setHeureManuelle(boolean v)   { this.heureManuelle = v; }

    public int  getHeureFixee()                  { return heureFixee; }
    public void setHeureFixee(int v)             { this.heureFixee = v; }

    public int  getMinuteFixee()                 { return minuteFixee; }
    public void setMinuteFixee(int v)            { this.minuteFixee = v; }

    public int  getSecondeFixee()                { return secondeFixee; }
    public void setSecondeFixee(int v)           { this.secondeFixee = v; }

    public ArrayList<ElementMontre> getElements()            { return elements; }
    public void setElements(ArrayList<ElementMontre> v)      { this.elements = v; }
}
