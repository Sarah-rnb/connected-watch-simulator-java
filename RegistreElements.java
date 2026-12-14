import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registre central des fabriques d'éléments de montre.
 *
 * RÔLE :
 * Associe chaque type d'élément (identifié par son nom textuel) à une "fabrique"
 * capable de reconstruire cet élément depuis une ligne de texte sauvegardée.
 * Sauvegarde.java utilise ce registre au chargement.
 *
 * EXTENSIBILITÉ (principe ouvert/fermé) :
 * Pour ajouter un nouvel élément SANS modifier le code existant :
 *   1. Créer une classe qui étend ElementMontre (ex : Podometre)
 *   2. Appeler RegistreElements.enregistrer("podometre", new Fabrique() { ... })
 *      depuis Main.java ou depuis un bloc statique de la nouvelle classe.
 * Aucune modification de Sauvegarde.java ou PanneauControle.java n'est nécessaire.
 *
 * CONCEPTION :
 * L'interface Fabrique est une interface à une seule méthode (patron "stratégie").
 * Les implémentations sont des classes anonymes, compatibles Java 6+.
 */
public class RegistreElements {

    /*Interface définissant le contrat de reconstruction d'un élément.
     * Chaque type d'élément possède une implémentation qui lit ses données
     * depuis le tableau de chaînes issu de la ligne sauvegardée.*/
	 
    public interface Fabrique {
        /**
         * Reconstruit un ElementMontre à partir des parties de sa ligne sauvegardée.
         *
         * @param parties le tableau issu de texte.split(",")
         *                parties[0] = type, parties[1] = posX, parties[2] = posY,
         *                parties[3..] = données spécifiques + couleur R,G,B
         * @return l'élément reconstruit et configuré
         */
        ElementMontre creer(String[] parties);
    }

    /**
     * Table de correspondance : nom du type → fabrique associée.
     * LinkedHashMap préserve l'ordre d'insertion (utile pour les futures listes).
     */
    private static final Map<String, Fabrique> registre = new LinkedHashMap<String, Fabrique>();

    // enregistrement de tous les types natifs au chargement de la classe
    static {

        // --- Batterie ---
        // Format : "batterie,posX,posY,niveau,R,G,B"
        enregistrer("batterie", new Fabrique() {
            @Override
            public ElementMontre creer(String[] parties) {
                Batterie b = new Batterie(
                    Integer.parseInt(parties[1]),
                    Integer.parseInt(parties[2])
                );
                b.setNiveau(Integer.parseInt(parties[3]));
                // Restauration de la couleur si présente (parties 4,5,6)
                if (parties.length >= 7) {
                    b.setCouleurElement(new java.awt.Color(
                        Integer.parseInt(parties[4].trim()),
                        Integer.parseInt(parties[5].trim()),
                        Integer.parseInt(parties[6].trim())
                    ));
                }
                return b;
            }
        });

        // --- Rythme cardiaque ---
        // Format : "rythmeCardiaque,posX,posY,bpm,R,G,B"
        enregistrer("rythmeCardiaque", new Fabrique() {
            @Override
            public ElementMontre creer(String[] parties) {
                RythmeCardiaque rc = new RythmeCardiaque(
                    Integer.parseInt(parties[1]),
                    Integer.parseInt(parties[2])
                );
                rc.setBpm(Integer.parseInt(parties[3]));
                if (parties.length >= 7) {
                    rc.setCouleurElement(new java.awt.Color(
                        Integer.parseInt(parties[4].trim()),
                        Integer.parseInt(parties[5].trim()),
                        Integer.parseInt(parties[6].trim())
                    ));
                }
                return rc;
            }
        });

        // --- Date ---
        // Format : "date,posX,posY,format,R,G,B"
        enregistrer("date", new Fabrique() {
            @Override
            public ElementMontre creer(String[] parties) {
                DateElement de = new DateElement(
                    Integer.parseInt(parties[1]),
                    Integer.parseInt(parties[2])
                );
                de.setFormat(parties[3]);
                if (parties.length >= 7) {
                    de.setCouleurElement(new java.awt.Color(
                        Integer.parseInt(parties[4].trim()),
                        Integer.parseInt(parties[5].trim()),
                        Integer.parseInt(parties[6].trim())
                    ));
                }
                return de;
            }
        });

        // --- Secondes ---
        // Format : "secondes,posX,posY,mode,R,G,B"
        enregistrer("secondes", new Fabrique() {
            @Override
            public ElementMontre creer(String[] parties) {
                Secondes sec = new Secondes(
                    Integer.parseInt(parties[1]),
                    Integer.parseInt(parties[2])
                );
                sec.setMode(parties[3]);
                if (parties.length >= 7) {
                    sec.setCouleurElement(new java.awt.Color(
                        Integer.parseInt(parties[4].trim()),
                        Integer.parseInt(parties[5].trim()),
                        Integer.parseInt(parties[6].trim())
                    ));
                }
                return sec;
            }
        });

        // --- Température ---
        // Format : "temperature,posX,posY,valeur,unite,R,G,B"
        enregistrer("temperature", new Fabrique() {
            @Override
            public ElementMontre creer(String[] parties) {
                Temperature temp = new Temperature(
                    Integer.parseInt(parties[1]),
                    Integer.parseInt(parties[2])
                );
                temp.setValeur(Double.parseDouble(parties[3]));
                temp.setUnite(parties[4]);
                if (parties.length >= 8) {
                    temp.setCouleurElement(new java.awt.Color(
                        Integer.parseInt(parties[5].trim()),
                        Integer.parseInt(parties[6].trim()),
                        Integer.parseInt(parties[7].trim())
                    ));
                }
                return temp;
            }
        });
    }

    /**
     * Enregistre (ou remplace) la fabrique associée à un type d'élément.
     * Peut être appelé depuis Main.java pour étendre le système sans modifier ce fichier.
     *
     * @param type     nom du type d'élément (ex : "podometre")
     * @param fabrique l'objet capable de reconstruire cet élément
     */
    public static void enregistrer(String type, Fabrique fabrique) {
        registre.put(type, fabrique);
    }

    /**
     * Reconstruit un élément à partir de sa ligne de texte sauvegardée.
     * Délègue à la fabrique associée au type détecté dans la ligne.
     *
     * @param texte la ligne de texte (ex : "batterie,0,35,75,255,255,255")
     * @return l'élément reconstruit, ou null si la ligne est vide ou le type inconnu
     */
    public static ElementMontre reconstruire(String texte) {
        if (texte == null || texte.isEmpty()) return null;

        String[] parties = texte.split(",");
        String   type    = parties[0];
        Fabrique fab     = registre.get(type);

        if (fab == null) {
            // Type inconnu : on ignore cet élément sans faire planter le programme
            System.out.println("[RegistreElements] Type d'élément inconnu ignoré : " + type);
            return null;
        }

        return fab.creer(parties);
    }

    /**
     * Indique si un type d'élément est connu du registre.
     *
     * @param type le nom du type à tester
     * @return true si une fabrique est enregistrée pour ce type
     */
    public static boolean estConnu(String type) {
        return registre.containsKey(type);
    }
}
