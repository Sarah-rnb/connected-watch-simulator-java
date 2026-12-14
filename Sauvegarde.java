import java.io.*;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Properties; // gestion du format .properties
import java.util.ArrayList;
import javax.imageio.ImageIO;

/**
 * Gère la sauvegarde et le chargement d'une montre dans un fichier .properties.
 *
 * FORMAT DE FICHIER :
 * Fichier texte clé=valeur, lisible et modifiable à la main.
 * Chaque propriété scalaire (couleur, entier, booléen, texte) est stockée
 * directement. Les éléments optionnels sont sérialisés ligne par ligne via
 * ElementMontre.versTexte() et reconstruits via RegistreElements.
 *
 * ROBUSTESSE :
 * Toute erreur de format (valeur non numérique, champ manquant, fichier corrompu)
 * est capturée et remontée sous forme d'IOException avec un message explicite,
 * pour que l'interface puisse afficher un message d'erreur sans planter.
 *
 * EXTENSIBILITÉ :
 * Cette classe ne connaît pas les types concrets d'éléments. Elle délègue
 * la reconstruction à RegistreElements. Ajouter un nouveau type d'élément
 * ne nécessite donc aucune modification ici.
 */
public class Sauvegarde {

    /**
     * Sauvegarde l'état complet de la montre dans le fichier indiqué.
     *
     * @param montre       la montre à sauvegarder
     * @param cheminFichier chemin du fichier de sortie (.properties)
     * @throws IOException si le fichier ne peut pas être créé ou écrit
     */
    public static void sauvegarder(Montre montre, String cheminFichier) throws IOException {
        Properties props = new Properties();

        // --- Propriétés générales ---
        props.setProperty("formeBoitier",  montre.getFormeBoitier());
        props.setProperty("modeAffichage", montre.getModeAffichage());
        props.setProperty("degrade",       String.valueOf(montre.isDegrade()));
        props.setProperty("heureManuelle", String.valueOf(montre.isHeureManuelle()));
        props.setProperty("heureFixee",    String.valueOf(montre.getHeureFixee()));
        props.setProperty("minuteFixee",   String.valueOf(montre.getMinuteFixee()));
        props.setProperty("secondeFixee",  String.valueOf(montre.getSecondeFixee()));

        // --- Couleurs (format "R,G,B") ---
        props.setProperty("couleurFond",      couleurEnTexte(montre.getCouleurFond()));
        props.setProperty("couleurDegrade2",  couleurEnTexte(montre.getCouleurDegrade2()));
        props.setProperty("couleurAiguilles", couleurEnTexte(montre.getCouleurAiguilles()));
        props.setProperty("couleurContour",   couleurEnTexte(montre.getCouleurContour()));
        props.setProperty("couleurTexte",     couleurEnTexte(montre.getCouleurTexte()));

        // --- Image de fond ---
        props.setProperty("imageFondActive", String.valueOf(montre.isImageFondActive()));
        props.setProperty("cheminImageFond", montre.getCheminImageFond() != null
                                              ? montre.getCheminImageFond() : "");

        // --- Dimensions et tailles ---
        props.setProperty("tailleBoitier",   String.valueOf(montre.getTailleBoitier()));
        props.setProperty("tailleAiguilles", String.valueOf(montre.getTailleAiguilles()));

        // --- Police du mode numérique ---
        props.setProperty("policeNumerique",       montre.getPoliceNumerique());
        props.setProperty("taillePoliceNumerique", String.valueOf(montre.getTaillePoliceNumerique()));

        // --- Éléments optionnels ---
        ArrayList<ElementMontre> elements = montre.getElements();
        props.setProperty("nbElements", String.valueOf(elements.size()));
        for (int i = 0; i < elements.size(); i++) {
            ElementMontre e = elements.get(i);
            // Chaque élément sait se sérialiser via versTexte()
            props.setProperty("element_" + i,              e.versTexte());
            props.setProperty("element_" + i + "_visible", String.valueOf(e.isVisible()));
        }

        // Écriture dans le fichier
        FileOutputStream fos = new FileOutputStream(cheminFichier);
        try {
            props.store(fos, "Sauvegarde montre connectee");
        } finally {
            fos.close();
        }
    }

    /**
     * Charge une montre depuis un fichier .properties.
     * Toutes les erreurs de format sont converties en IOException explicite.
     *
     * @param cheminFichier chemin du fichier à lire
     * @return la Montre reconstruite avec toutes ses propriétés
     * @throws IOException si le fichier est introuvable, illisible ou mal formé
     */
    public static Montre charger(String cheminFichier) throws IOException {
        Properties props = new Properties();
        FileInputStream fis = new FileInputStream(cheminFichier);
        try {
            props.load(fis);
        } finally {
            fis.close();
        }

        // Isolation du parsing : toute exception de format devient une IOException claire
        try {
            return construireMontre(props);
        } catch (NumberFormatException ex) {
            throw new IOException("Fichier invalide : valeur numérique incorrecte (" + ex.getMessage() + ")", ex);
        } catch (ArrayIndexOutOfBoundsException ex) {
            throw new IOException("Fichier invalide : données manquantes dans un élément.", ex);
        } catch (Exception ex) {
            throw new IOException("Fichier invalide ou corrompu : " + ex.getMessage(), ex);
        }
    }

    // =========================================================================
    // Méthode privée de construction (séparée pour lisibilité)
    // =========================================================================

    /**
     * Construit une Montre complète à partir des propriétés lues.
     * Les valeurs manquantes sont remplacées par des valeurs par défaut.
     *
     * @param props les propriétés lues depuis le fichier
     * @return la Montre reconstruite
     * @throws Exception si un champ est mal formé (capturé par charger())
     */
    private static Montre construireMontre(Properties props) throws Exception {
        Montre montre = new Montre();

        // --- Propriétés générales ---
        montre.setFormeBoitier(props.getProperty("formeBoitier",    Montre.FORME_RONDE));
        montre.setModeAffichage(props.getProperty("modeAffichage",  Montre.MODE_ANALOGIQUE));
        montre.setDegrade(Boolean.parseBoolean(props.getProperty("degrade",        "false")));
        montre.setHeureManuelle(Boolean.parseBoolean(props.getProperty("heureManuelle", "false")));
        montre.setHeureFixee(Integer.parseInt(props.getProperty("heureFixee",      "10")));
        montre.setMinuteFixee(Integer.parseInt(props.getProperty("minuteFixee",    "10")));
        montre.setSecondeFixee(Integer.parseInt(props.getProperty("secondeFixee",  "0")));

        // --- Couleurs ---
        montre.setCouleurFond(texteCouleur(props.getProperty("couleurFond",       "10,20,60")));
        montre.setCouleurDegrade2(texteCouleur(props.getProperty("couleurDegrade2",  "0,0,0")));
        montre.setCouleurAiguilles(texteCouleur(props.getProperty("couleurAiguilles","255,255,255")));
        montre.setCouleurContour(texteCouleur(props.getProperty("couleurContour",  "170,170,170")));
        montre.setCouleurTexte(texteCouleur(props.getProperty("couleurTexte",      "255,255,255")));

        // --- Image de fond ---
        // On recharge le fichier image depuis son chemin si disponible
        boolean imageFondActive = Boolean.parseBoolean(props.getProperty("imageFondActive", "false"));
        String  cheminImage     = props.getProperty("cheminImageFond", "");
        montre.setCheminImageFond(cheminImage);
        if (imageFondActive && cheminImage != null && !cheminImage.isEmpty()) {
            File fichierImage = new File(cheminImage);
            if (fichierImage.exists()) {
                BufferedImage img = ImageIO.read(fichierImage);
                if (img != null) {
                    montre.setImageFond(img);
                    montre.setImageFondActive(true);
                }
                // Si format non reconnu : imageFondActive reste false, pas d'erreur
            }
            // Si le fichier n'existe plus : pas d'erreur, fond revient à la couleur
        }

        // --- Tailles ---
        int taille = Integer.parseInt(props.getProperty("tailleBoitier", "300"));
        taille = Math.max(150, Math.min(500, taille)); // clampage dans les bornes valides
        montre.setTailleBoitier(taille);

        int tailleAig = Integer.parseInt(props.getProperty("tailleAiguilles", "100"));
        tailleAig = Math.max(30, Math.min(200, tailleAig));
        montre.setTailleAiguilles(tailleAig);

        // --- Police numérique ---
        montre.setPoliceNumerique(props.getProperty("policeNumerique", "Monospaced"));
        int taillePolice = Integer.parseInt(props.getProperty("taillePoliceNumerique", "0"));
        montre.setTaillePoliceNumerique(taillePolice);

        // --- Reconstruction des éléments optionnels ---
        int nbElements = Integer.parseInt(props.getProperty("nbElements", "0"));
        for (int i = 0; i < nbElements; i++) {
            String infos    = props.getProperty("element_" + i);
            boolean visible = Boolean.parseBoolean(props.getProperty("element_" + i + "_visible", "true"));

            // Délégation au registre : aucun switch ici
            ElementMontre elem = reconstruireElement(infos);
            if (elem != null) {
                elem.setVisible(visible);
                montre.ajouterElement(elem);
            }
        }

        return montre;
    }

    // =========================================================================
    // Méthodes utilitaires privées
    // =========================================================================

    /**
     * Délègue la reconstruction d'un élément à RegistreElements.
     * Aucun switch : le registre connaît tous les types.
     *
     * @param texte la ligne sérialisée de l'élément
     * @return l'élément reconstruit, ou null si type inconnu
     */
    private static ElementMontre reconstruireElement(String texte) {
        return RegistreElements.reconstruire(texte);
    }

    /**
     * Convertit une couleur AWT en chaîne "R,G,B".
     *
     * @param c la couleur à convertir
     * @return représentation textuelle de la couleur
     */
    private static String couleurEnTexte(Color c) {
        return c.getRed() + "," + c.getGreen() + "," + c.getBlue();
    }

    /**
     * Reconstruit une couleur AWT depuis une chaîne "R,G,B".
     *
     * @param texte la chaîne de la forme "255,128,0"
     * @return la couleur AWT correspondante
     */
    private static Color texteCouleur(String texte) {
        String[] parties = texte.split(",");
        return new Color(
            Integer.parseInt(parties[0].trim()),
            Integer.parseInt(parties[1].trim()),
            Integer.parseInt(parties[2].trim())
        );
    }
}
