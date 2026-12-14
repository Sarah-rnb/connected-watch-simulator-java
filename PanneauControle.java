import javax.swing.*; // composants graphiques
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*; //apparence et mise en page
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File; //fichiers
import java.io.IOException;
import java.time.LocalTime; //heure actuelle
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO; //lecture d'image

/**
 * Panneau de contrôle situé à droite de la fenêtre.
 *
 * Permet à l'utilisateur de modifier en temps réel toutes les propriétés
 * de la montre : apparence, éléments, heure, et sauvegarde/chargement.
 *
 * ORGANISATION EN SECTIONS :
 *   - Boîtier    : forme (ronde/carrée), taille via slider + spinner
 *   - Affichage  : analogique/numérique, police et taille du texte
 *   - Couleurs   : fond, dégradé, aiguilles (+ taille), contour, texte
 *   - Fond       : activation d'une image de fond personnalisée
 *   - Éléments   : batterie, rythme cardiaque, date, secondes, température
 *                  (chacun avec visibilité, position X/Y, couleur)
 *   - Heure      : mode système ou manuel (H:M:S réglables)
 *   - Fichier    : sauvegarde et chargement au format .properties
 *
 * SYNCHRONISATION :
 * Le flag enCoursDeRafraichissement évite les boucles infinies entre les
 * listeners (ex : spinner qui déclenche slider qui redéclenche spinner).
 * rafraichirControles() remet à jour tous les contrôles depuis le modèle.
 *
 * CHARGEMENT :
 * Après chargement d'un fichier, fenetre.remplacerMontre() est appelé
 * pour mettre à jour toutes les références en un seul point.
 */
public class PanneauControle extends JPanel {

    // Référence à la fenêtre principale (pour remplacerMontre)
    private FenetreApplication fenetre;

    private Montre        montre;
    private PanneauMontre panneauMontre;

	// palete de couleurs
    private LinkedHashMap<String, Color> palette;

    // boîtier
    private JRadioButton boutonRonde, boutonCarree;
    private JSpinner     spinnerTailleBoitier; // FONCTIONNALITÉ 5
    private JSlider      sliderTailleBoitier;  // curseur taille boîtier

    // affichage
    private JRadioButton boutonAnalogique, boutonNumerique;

    // couleurs fond / dégradé / aiguilles
    private JComboBox<String> comboCouleurFond, comboCouleurDegrade, comboCouleurAiguilles;
    private JSlider           sliderTailleAiguilles; // FONCTIONNALITÉ 7
    private JCheckBox         caseDegrade;
    private JLabel            apercuFond, apercuDegrade, apercuAiguilles;

    // couleurs personnalisées
    private JComboBox<String> comboCouleurContour, comboCouleurTexte;
    private JComboBox<String> comboCouleurBat, comboCouleurRythme, comboCouleurDate,
                              comboCouleurSecondes, comboCouleurTemp;
    private JLabel apercuContour, apercuTexte;
    private JLabel apercuBatterie, apercuRythme, apercuDate, apercuSecondes, apercuTemperature;

    // FONCTIONNALITÉ 6 : police et taille du texte numérique
    private JComboBox<String> comboPoliceNumerique;
    private JSpinner          spinnerTaillePolice;

    // fond d'écran
    private JCheckBox caseFondEcran;
    private JLabel    labelFichierImage;
    // éléments optionnels
    private JCheckBox caseBatterie, caseRythme, caseDate, caseSecondes, caseTemperature;
    private JSpinner  spinnerNiveauBat, spinnerBatX, spinnerBatY;
    private JSpinner  spinnerBpm, spinnerRythmeX, spinnerRythmeY;
    private JComboBox<String> comboFormatDate;
    private JSpinner  spinnerDateX, spinnerDateY;
    private JComboBox<String> comboModeSecondes;
    private JLabel    labelInfoSecondes;
    private JSpinner  spinnerSecondesX, spinnerSecondesY;
    private JSpinner  spinnerTempValeur, spinnerTempX, spinnerTempY;
    private JComboBox<String> comboUniteTemp;

    // heure
    private JRadioButton boutonHeureSys, boutonHeureManu;
    private JSpinner     spinnerH, spinnerM, spinnerS;
    private JPanel       panneauHeureManu;

    // sauvegarde
    private JTextField champFichier;

    // Flag pour éviter les boucles dans les listeners (spinner slider)
    private boolean enCoursDeRafraichissement = false;
		
		// constructeur 
    public PanneauControle(FenetreApplication fenetre, Montre montre, PanneauMontre panneauMontre) {
        this.fenetre       = fenetre;
        this.montre        = montre;
        this.panneauMontre = panneauMontre;
        initialiserPalette();
        construireInterface();
        rafraichirControles();
    }

    /** Permet à FenetreApplication de mettre à jour la référence montre après un chargement. */
    public void setMontre(Montre montre) {
        this.montre = montre; // remplacer la montre liee au panneau 
    }


	// 
    private void initialiserPalette() {
		// les couleurs vont apparaitre dans le meme ordre pour chaque element 
        palette = new LinkedHashMap<>();
        palette.put("Bleu nuit",    new Color(10,  20,  60));
        palette.put("Noir",         Color.BLACK);
        palette.put("Gris foncé",   new Color(40,  40,  40));
        palette.put("Gris",         new Color(100, 100, 100));
        palette.put("Blanc",        Color.WHITE);
        palette.put("Bleu ciel",    new Color(50,  150, 220));
        palette.put("Bleu marine",  new Color(0,   30,  100));
        palette.put("Rouge sombre", new Color(100, 10,  10));
        palette.put("Vert forêt",   new Color(0,   80,  30));
        palette.put("Or",           new Color(160, 120, 10));
        palette.put("Violet",       new Color(60,  0,   100));
        palette.put("Marron",       new Color(80,  40,  10));
        palette.put("Orange",       new Color(180, 80,  0));
    }

	
    private void construireInterface() {
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        this.setBackground(new Color(50, 50, 50));
		
		// chaque partie du panneau est cree par une methode separee 
        ajouterSection(creerSectionBoitier());
        ajouterSection(creerSectionAffichage());
        ajouterSection(creerSectionCouleurs());
        ajouterSection(creerSectionFondEcran());
        ajouterSection(creerSectionElements());
        ajouterSection(creerSectionHeure());
        ajouterSection(creerSectionSauvegarde());

        this.add(Box.createVerticalGlue());
    }
	
		// apres dajouter une section on ajoute un espace 
    private void ajouterSection(JPanel section) {
        this.add(section);
        this.add(Box.createRigidArea(new Dimension(0, 6)));
    }

    // ===== BOÎTIER =====

    private JPanel creerSectionBoitier() {
        JPanel panneau = creerPanneauGroupe("Boîtier");
        boutonRonde  = new JRadioButton("Ronde");
        boutonCarree = new JRadioButton("Carrée");
        styleRadio(boutonRonde);
        styleRadio(boutonCarree);

        ButtonGroup groupe = new ButtonGroup();
        groupe.add(boutonRonde);
        groupe.add(boutonCarree);

        ActionListener alBoitier = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                montre.setFormeBoitier(boutonRonde.isSelected() ? Montre.FORME_RONDE : Montre.FORME_CARREE);
                panneauMontre.repaint();
            }
        };
        boutonRonde.addActionListener(alBoitier);
        boutonCarree.addActionListener(alBoitier);

        // FONCTIONNALITÉ 5 : spinner de taille
        spinnerTailleBoitier = new JSpinner(new SpinnerNumberModel(300, 150, 500, 10));
        spinnerTailleBoitier.setFont(new Font("Arial", Font.PLAIN, 11));
        ((JSpinner.DefaultEditor) spinnerTailleBoitier.getEditor()).getTextField().setColumns(4);

        // Curseur (JSlider) pour la taille du boîtier
        sliderTailleBoitier = new JSlider(JSlider.HORIZONTAL, 150, 500, 300);
        sliderTailleBoitier.setMajorTickSpacing(100);
        sliderTailleBoitier.setMinorTickSpacing(10);
        sliderTailleBoitier.setPaintTicks(true);
        sliderTailleBoitier.setPaintLabels(true);
        sliderTailleBoitier.setSnapToTicks(false);
        sliderTailleBoitier.setBackground(new Color(55, 55, 55));
        sliderTailleBoitier.setForeground(new Color(200, 200, 200));
        sliderTailleBoitier.setFont(new Font("Arial", Font.PLAIN, 9));
        sliderTailleBoitier.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        sliderTailleBoitier.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Listener partagé : spinner ↔ slider synchronisés
        ChangeListener clTaille = new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (enCoursDeRafraichissement) return;
                enCoursDeRafraichissement = true;
                int val;
                if (e.getSource() == sliderTailleBoitier) {
                    val = sliderTailleBoitier.getValue();
                    spinnerTailleBoitier.setValue(val);
                } else {
                    val = (Integer) spinnerTailleBoitier.getValue();
                    sliderTailleBoitier.setValue(val);
                }
                enCoursDeRafraichissement = false;
                montre.setTailleBoitier(val);
                panneauMontre.mettreAJourTaille();
                panneauMontre.repaint();
            }
        };
        spinnerTailleBoitier.addChangeListener(clTaille);
        sliderTailleBoitier.addChangeListener(clTaille);

        panneau.add(creerLigne(boutonRonde, boutonCarree));
        panneau.add(creerLigne(labelStyle("Taille :"), spinnerTailleBoitier, labelStyle("px")));
        panneau.add(sliderTailleBoitier);
        return panneau;
    }

    // ===== AFFICHAGE =====

    private JPanel creerSectionAffichage() {
        JPanel panneau = creerPanneauGroupe("Affichage");
        boutonAnalogique = new JRadioButton("Analogique");
        boutonNumerique  = new JRadioButton("Numérique");
        styleRadio(boutonAnalogique);
        styleRadio(boutonNumerique);

        ButtonGroup groupe = new ButtonGroup();
        groupe.add(boutonAnalogique);
        groupe.add(boutonNumerique);

        ActionListener alAffichage = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                montre.setModeAffichage(boutonAnalogique.isSelected()
                        ? Montre.MODE_ANALOGIQUE : Montre.MODE_NUMERIQUE);
                mettreAJourInfoSecondes();
                panneauMontre.repaint();
            }
        };
        boutonAnalogique.addActionListener(alAffichage);
        boutonNumerique.addActionListener(alAffichage);

        // FONCTIONNALITÉ 6 : police et taille du texte numérique
        comboPoliceNumerique = new JComboBox<>(new String[]{"Monospaced", "Arial", "Serif"});
        styleCombo(comboPoliceNumerique);
        comboPoliceNumerique.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (enCoursDeRafraichissement) return;
                montre.setPoliceNumerique((String) comboPoliceNumerique.getSelectedItem());
                panneauMontre.repaint();
            }
        });

        spinnerTaillePolice = new JSpinner(new SpinnerNumberModel(0, 0, 80, 2));
        spinnerTaillePolice.setFont(new Font("Arial", Font.PLAIN, 11));
        ((JSpinner.DefaultEditor) spinnerTaillePolice.getEditor()).getTextField().setColumns(3);
        spinnerTaillePolice.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (enCoursDeRafraichissement) return;
                montre.setTaillePoliceNumerique((Integer) spinnerTaillePolice.getValue());
                panneauMontre.repaint();
            }
        });

        JLabel labelPolice = labelStyle("(0 = auto)");
        labelPolice.setFont(new Font("Arial", Font.ITALIC, 9));

        panneau.add(creerLigne(boutonAnalogique, boutonNumerique));
        panneau.add(creerLigne(labelStyle("Police num. :"), comboPoliceNumerique));
        panneau.add(creerLigne(labelStyle("Taille :"), spinnerTaillePolice, labelPolice));
        return panneau;
    }

    // ===== COULEURS =====

    private JPanel creerSectionCouleurs() {
        JPanel panneau = creerPanneauGroupe("Couleurs");

        // Fond
        apercuFond       = creerApercuCouleur(montre.getCouleurFond());
        comboCouleurFond = creerComboPalette();
        comboCouleurFond.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = getCouleurCombo(comboCouleurFond);
                montre.setCouleurFond(c);
                apercuFond.setBackground(c);
                panneauMontre.repaint();
            }
        });
        panneau.add(creerLigne(labelStyle("Fond :"), comboCouleurFond, apercuFond));

        // Dégradé
        caseDegrade         = new JCheckBox("Dégradé");
        styleCaseCocher(caseDegrade);
        apercuDegrade       = creerApercuCouleur(montre.getCouleurDegrade2());
        comboCouleurDegrade = creerComboPalette();
        comboCouleurDegrade.setEnabled(false);
        apercuDegrade.setEnabled(false);

        caseDegrade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean actif = caseDegrade.isSelected();
                montre.setDegrade(actif);
                comboCouleurDegrade.setEnabled(actif);
                apercuDegrade.setEnabled(actif);
                panneauMontre.repaint();
            }
        });
        comboCouleurDegrade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = getCouleurCombo(comboCouleurDegrade);
                montre.setCouleurDegrade2(c);
                apercuDegrade.setBackground(c);
                panneauMontre.repaint();
            }
        });
        panneau.add(creerLigne(caseDegrade, comboCouleurDegrade, apercuDegrade));

        // Aiguilles
        apercuAiguilles       = creerApercuCouleur(montre.getCouleurAiguilles());
        comboCouleurAiguilles = creerComboPalette();
        comboCouleurAiguilles.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = getCouleurCombo(comboCouleurAiguilles);
                montre.setCouleurAiguilles(c);
                apercuAiguilles.setBackground(c);
                panneauMontre.repaint();
            }
        });
        // Slider taille aiguilles
        sliderTailleAiguilles = new JSlider(JSlider.HORIZONTAL, 30, 200, 100);
        sliderTailleAiguilles.setMajorTickSpacing(50);
        sliderTailleAiguilles.setMinorTickSpacing(10);
        sliderTailleAiguilles.setPaintTicks(true);
        sliderTailleAiguilles.setPaintLabels(true);
        sliderTailleAiguilles.setFont(new Font("Arial", Font.PLAIN, 9));
        sliderTailleAiguilles.setBackground(new Color(55, 55, 55));
        sliderTailleAiguilles.setForeground(new Color(200, 200, 200));
        sliderTailleAiguilles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        sliderTailleAiguilles.setAlignmentX(Component.LEFT_ALIGNMENT);
        sliderTailleAiguilles.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (enCoursDeRafraichissement) return;
                montre.setTailleAiguilles(sliderTailleAiguilles.getValue());
                panneauMontre.repaint();
            }
        });

        panneau.add(creerLigne(labelStyle("Aiguilles :"), comboCouleurAiguilles, apercuAiguilles));
        panneau.add(creerLigne(labelStyle("Taille aiguilles :")));
        panneau.add(sliderTailleAiguilles);

        // Contour
        apercuContour       = creerApercuCouleur(montre.getCouleurContour());
        comboCouleurContour = creerComboPalette();
        comboCouleurContour.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = getCouleurCombo(comboCouleurContour);
                montre.setCouleurContour(c);
                apercuContour.setBackground(c);
                panneauMontre.repaint();
            }
        });
        panneau.add(creerLigne(labelStyle("Contour :"), comboCouleurContour, apercuContour));

        // Texte HH:MM
        apercuTexte       = creerApercuCouleur(montre.getCouleurTexte());
        comboCouleurTexte = creerComboPalette();
        comboCouleurTexte.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color c = getCouleurCombo(comboCouleurTexte);
                montre.setCouleurTexte(c);
                apercuTexte.setBackground(c);
                panneauMontre.repaint();
            }
        });
        panneau.add(creerLigne(labelStyle("Texte HH:MM :"), comboCouleurTexte, apercuTexte));

        return panneau;
    }

    // ===== FOND D'ÉCRAN =====

    private JPanel creerSectionFondEcran() {
        JPanel panneau = creerPanneauGroupe("Fond d'écran");

        caseFondEcran = new JCheckBox("Activer image");
        styleCaseCocher(caseFondEcran);

        labelFichierImage = new JLabel("Aucune image");
        labelFichierImage.setForeground(new Color(180, 180, 180));
        labelFichierImage.setFont(new Font("Arial", Font.ITALIC, 10));

        JButton boutonChoisirImage = creerBouton("Parcourir…");
        boutonChoisirImage.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                choisirImageFond();
            }
        });

        caseFondEcran.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                montre.setImageFondActive(caseFondEcran.isSelected());
                panneauMontre.repaint();
            }
        });

        panneau.add(creerLigne(caseFondEcran, boutonChoisirImage));
        panneau.add(creerLigne(labelFichierImage));
        return panneau;
    }

    /*on mémorise le chemin du fichier image dans la montre. */
    private void choisirImageFond() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Choisir une image de fond");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Images (JPG, PNG, BMP, GIF)", "jpg", "jpeg", "png", "bmp", "gif"));
        if (fc.showOpenDialog(SwingUtilities.getWindowAncestor(this)) == JFileChooser.APPROVE_OPTION) {
            File fichier = fc.getSelectedFile();
            try {
                BufferedImage img = ImageIO.read(fichier);
                if (img != null) {
                    montre.setImageFond(img);
                    montre.setImageFondActive(true);
                    montre.setCheminImageFond(fichier.getAbsolutePath()); // CORRECTION 2
                    caseFondEcran.setSelected(true);
                    String nom = fichier.getName();
                    if (nom.length() > 22) nom = nom.substring(0, 19) + "…";
                    labelFichierImage.setText(nom);
                    panneauMontre.repaint();
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ===== ÉLÉMENTS OPTIONNELS =====

    private JPanel creerSectionElements() {
        JPanel panneau = creerPanneauGroupe("Éléments");

        // --- BATTERIE ---
        caseBatterie     = creerCaseCocher("Batterie");
        spinnerNiveauBat = creerSpinner(75, 0, 100, 1);
        spinnerBatX      = creerSpinner(0, -90, 90, 5);
        spinnerBatY      = creerSpinner(35, -90, 90, 5);
        apercuBatterie   = creerApercuCouleur(Color.WHITE);
        comboCouleurBat  = creerComboPalette();
        comboCouleurBat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ElementMontre elem = montre.getElement("batterie");
                if (elem == null) return;
                Color c = getCouleurCombo(comboCouleurBat);
                elem.setCouleurElement(c);
                apercuBatterie.setBackground(c);
                panneauMontre.repaint();
            }
        });
        caseBatterie.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean actif = caseBatterie.isSelected();
                spinnerNiveauBat.setEnabled(actif);
                spinnerBatX.setEnabled(actif);
                spinnerBatY.setEnabled(actif);
                ElementMontre elem = montre.getElement("batterie");
                if (elem != null) elem.setVisible(actif);
                panneauMontre.repaint();
            }
        });
        spinnerNiveauBat.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Batterie bat = (Batterie) montre.getElement("batterie");
                if (bat != null) {
                    bat.setNiveau((Integer) spinnerNiveauBat.getValue());
                    panneauMontre.repaint();
                }
            }
        });
        ajouterListeursPosition(spinnerBatX, spinnerBatY, "batterie");

        panneau.add(creerLigne(caseBatterie, labelStyle("Niveau:"), spinnerNiveauBat));
        panneau.add(creerLigne(comboCouleurBat, apercuBatterie));
        panneau.add(creerLigne(labelStyle("X:"), spinnerBatX, labelStyle("Y:"), spinnerBatY));

        // --- RYTHME CARDIAQUE ---
        caseRythme     = creerCaseCocher("Rythme cardiaque");
        spinnerBpm     = creerSpinner(72, 30, 220, 1);
        spinnerRythmeX = creerSpinner(-50, -90, 90, 5);
        spinnerRythmeY = creerSpinner(-65, -90, 90, 5);
        apercuRythme       = creerApercuCouleur(Color.WHITE);
        comboCouleurRythme = creerComboPalette();
        comboCouleurRythme.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ElementMontre elem = montre.getElement("rythmeCardiaque");
                if (elem == null) return;
                Color c = getCouleurCombo(comboCouleurRythme);
                elem.setCouleurElement(c);
                apercuRythme.setBackground(c);
                panneauMontre.repaint();
            }
        });
        caseRythme.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean actif = caseRythme.isSelected();
                spinnerBpm.setEnabled(actif);
                spinnerRythmeX.setEnabled(actif);
                spinnerRythmeY.setEnabled(actif);
                ElementMontre elem = montre.getElement("rythmeCardiaque");
                if (elem != null) elem.setVisible(actif);
                panneauMontre.repaint();
            }
        });
        spinnerBpm.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                RythmeCardiaque rc = (RythmeCardiaque) montre.getElement("rythmeCardiaque");
                if (rc != null) {
                    rc.setBpm((Integer) spinnerBpm.getValue());
                    panneauMontre.repaint();
                }
            }
        });
        ajouterListeursPosition(spinnerRythmeX, spinnerRythmeY, "rythmeCardiaque");

        panneau.add(Box.createRigidArea(new Dimension(0, 4)));
        panneau.add(creerLigne(caseRythme, labelStyle("BPM:"), spinnerBpm));
        panneau.add(creerLigne(comboCouleurRythme, apercuRythme));
        panneau.add(creerLigne(labelStyle("X:"), spinnerRythmeX, labelStyle("Y:"), spinnerRythmeY));

        // --- DATE ---
        caseDate = creerCaseCocher("Date");
        comboFormatDate = new JComboBox<>(new String[]{"JJ/MM", "JJ/MM/AAAA", "JJ MMM AAAA"});
        styleCombo(comboFormatDate);
        spinnerDateX = creerSpinner(50, -90, 90, 5);
        spinnerDateY = creerSpinner(-65, -90, 90, 5);
        apercuDate       = creerApercuCouleur(Color.WHITE);
        comboCouleurDate = creerComboPalette();
        comboCouleurDate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ElementMontre elem = montre.getElement("date");
                if (elem == null) return;
                Color c = getCouleurCombo(comboCouleurDate);
                elem.setCouleurElement(c);
                apercuDate.setBackground(c);
                panneauMontre.repaint();
            }
        });
        caseDate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean actif = caseDate.isSelected();
                comboFormatDate.setEnabled(actif);
                spinnerDateX.setEnabled(actif);
                spinnerDateY.setEnabled(actif);
                ElementMontre elem = montre.getElement("date");
                if (elem != null) elem.setVisible(actif);
                panneauMontre.repaint();
            }
        });
        comboFormatDate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                DateElement de = (DateElement) montre.getElement("date");
                if (de == null) return;
                int idx = comboFormatDate.getSelectedIndex();
                de.setFormat(idx == 0 ? DateElement.FORMAT_COURT
                           : idx == 1 ? DateElement.FORMAT_LONG
                                      : DateElement.FORMAT_LETTRES);
                panneauMontre.repaint();
            }
        });
        ajouterListeursPosition(spinnerDateX, spinnerDateY, "date");

        panneau.add(Box.createRigidArea(new Dimension(0, 4)));
        panneau.add(creerLigne(caseDate, comboFormatDate));
        panneau.add(creerLigne(comboCouleurDate, apercuDate));
        panneau.add(creerLigne(labelStyle("X:"), spinnerDateX, labelStyle("Y:"), spinnerDateY));

        // --- SECONDES ---
        caseSecondes = creerCaseCocher("Secondes");
        comboModeSecondes = new JComboBox<>(new String[]{"Trotteuse", "Numérique", "Mini-cadran"});
        styleCombo(comboModeSecondes);
        spinnerSecondesX = creerSpinner(55, -140, 140, 5);
        spinnerSecondesY = creerSpinner(12, -140, 140, 5);
        apercuSecondes       = creerApercuCouleur(new Color(210, 50, 50));
        comboCouleurSecondes = creerComboPalette();
        comboCouleurSecondes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ElementMontre elem = montre.getElement("secondes");
                if (elem == null) return;
                Color c = getCouleurCombo(comboCouleurSecondes);
                elem.setCouleurElement(c);
                apercuSecondes.setBackground(c);
                panneauMontre.repaint();
            }
        });

        labelInfoSecondes = new JLabel("(masquée en mode numérique)");
        labelInfoSecondes.setForeground(new Color(150, 150, 100));
        labelInfoSecondes.setFont(new Font("Arial", Font.ITALIC, 9));
        labelInfoSecondes.setVisible(false);

        caseSecondes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean actif = caseSecondes.isSelected();
                comboModeSecondes.setEnabled(actif);
                spinnerSecondesX.setEnabled(actif);
                spinnerSecondesY.setEnabled(actif);
                ElementMontre elem = montre.getElement("secondes");
                if (elem != null) elem.setVisible(actif);
                mettreAJourInfoSecondes();
                panneauMontre.repaint();
            }
        });
        comboModeSecondes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (enCoursDeRafraichissement) return;
                Secondes sec = (Secondes) montre.getElement("secondes");
                if (sec == null) return;
                int idxSec = comboModeSecondes.getSelectedIndex();
                sec.setMode(idxSec == 0 ? Secondes.MODE_TROTTEUSE
                           : idxSec == 1 ? Secondes.MODE_NUMERIQUE
                                         : Secondes.MODE_MINI_CADRAN);
                mettreAJourInfoSecondes();
                panneauMontre.repaint();
            }
        });
        ajouterListeursPosition(spinnerSecondesX, spinnerSecondesY, "secondes");

        panneau.add(Box.createRigidArea(new Dimension(0, 4)));
        panneau.add(creerLigne(caseSecondes, comboModeSecondes));
        panneau.add(creerLigne(labelInfoSecondes));
        panneau.add(creerLigne(comboCouleurSecondes, apercuSecondes));
        panneau.add(creerLigne(labelStyle("X:"), spinnerSecondesX, labelStyle("Y:"), spinnerSecondesY));

        // --- TEMPÉRATURE ---
        caseTemperature   = creerCaseCocher("Température");
        spinnerTempValeur = new JSpinner(new SpinnerNumberModel(22.5, -50.0, 60.0, 0.5));
        spinnerTempValeur.setFont(new Font("Arial", Font.PLAIN, 11));
        ((JSpinner.DefaultEditor) spinnerTempValeur.getEditor()).getTextField().setColumns(4);
        comboUniteTemp = new JComboBox<>(new String[]{"°C", "°F"});
        styleCombo(comboUniteTemp);
        spinnerTempX      = creerSpinner(0, -90, 90, 5);
        spinnerTempY      = creerSpinner(85, -90, 90, 5);
        apercuTemperature = creerApercuCouleur(new Color(100, 180, 255));
        comboCouleurTemp  = creerComboPalette();
        comboCouleurTemp.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ElementMontre elem = montre.getElement("temperature");
                if (elem == null) return;
                Color c = getCouleurCombo(comboCouleurTemp);
                elem.setCouleurElement(c);
                apercuTemperature.setBackground(c);
                panneauMontre.repaint();
            }
        });
        caseTemperature.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean actif = caseTemperature.isSelected();
                spinnerTempValeur.setEnabled(actif);
                comboUniteTemp.setEnabled(actif);
                spinnerTempX.setEnabled(actif);
                spinnerTempY.setEnabled(actif);
                ElementMontre elem = montre.getElement("temperature");
                if (elem != null) elem.setVisible(actif);
                panneauMontre.repaint();
            }
        });
        spinnerTempValeur.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Temperature temp = (Temperature) montre.getElement("temperature");
                if (temp != null) {
                    temp.setValeur((Double) spinnerTempValeur.getValue());
                    panneauMontre.repaint();
                }
            }
        });
        comboUniteTemp.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (enCoursDeRafraichissement) return;
                Temperature temp = (Temperature) montre.getElement("temperature");
                if (temp != null) {
                    temp.setUnite((String) comboUniteTemp.getSelectedItem());
                    panneauMontre.repaint();
                }
            }
        });
        ajouterListeursPosition(spinnerTempX, spinnerTempY, "temperature");

        panneau.add(Box.createRigidArea(new Dimension(0, 4)));
        panneau.add(creerLigne(caseTemperature, spinnerTempValeur, comboUniteTemp));
        panneau.add(creerLigne(comboCouleurTemp, apercuTemperature));
        panneau.add(creerLigne(labelStyle("X:"), spinnerTempX, labelStyle("Y:"), spinnerTempY));

        return panneau;
    }

    private void mettreAJourInfoSecondes() {
        if (labelInfoSecondes == null) return;
        boolean modeNumerique    = montre.getModeAffichage().equals(Montre.MODE_NUMERIQUE);
        boolean trotteuseChoisie = comboModeSecondes.getSelectedIndex() == 0;
        boolean secondesActives  = caseSecondes.isSelected();
        // La trotteuse est masquée en mode numérique ; mini-cadran et num. secondes passent
        labelInfoSecondes.setVisible(modeNumerique && trotteuseChoisie && secondesActives);
    }

    // ===== HEURE =====

    private JPanel creerSectionHeure() {
        JPanel panneau = creerPanneauGroupe("Heure");

        boutonHeureSys  = new JRadioButton("Heure système");
        boutonHeureManu = new JRadioButton("Heure manuelle");
        styleRadio(boutonHeureSys);
        styleRadio(boutonHeureManu);

        ButtonGroup groupe = new ButtonGroup();
        groupe.add(boutonHeureSys);
        groupe.add(boutonHeureManu);

        spinnerH = creerSpinner(LocalTime.now().getHour(),   0, 23, 1);
        spinnerM = creerSpinner(LocalTime.now().getMinute(), 0, 59, 1);
        spinnerS = creerSpinner(LocalTime.now().getSecond(), 0, 59, 1);

        panneauHeureManu = creerLigne(
            labelStyle("H:"), spinnerH,
            labelStyle("M:"), spinnerM,
            labelStyle("S:"), spinnerS
        );
        activerPanneau(panneauHeureManu, false);

        ActionListener alMode = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean manu = boutonHeureManu.isSelected();
                if (manu) {
                    LocalTime maintenant = LocalTime.now();
                    enCoursDeRafraichissement = true;
                    spinnerH.setValue(maintenant.getHour());
                    spinnerM.setValue(maintenant.getMinute());
                    spinnerS.setValue(maintenant.getSecond());
                    enCoursDeRafraichissement = false;
                    montre.setHeureFixee(maintenant.getHour());
                    montre.setMinuteFixee(maintenant.getMinute());
                    montre.setSecondeFixee(maintenant.getSecond());
                }
                montre.setHeureManuelle(manu);
                activerPanneau(panneauHeureManu, manu);
                panneauMontre.repaint();
            }
        };
        boutonHeureSys.addActionListener(alMode);
        boutonHeureManu.addActionListener(alMode);

        ChangeListener clHeure = new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (enCoursDeRafraichissement) return;
                if (!montre.isHeureManuelle()) return;
                montre.setHeureFixee((Integer) spinnerH.getValue());
                montre.setMinuteFixee((Integer) spinnerM.getValue());
                montre.setSecondeFixee((Integer) spinnerS.getValue());
                panneauMontre.repaint();
            }
        };
        spinnerH.addChangeListener(clHeure);
        spinnerM.addChangeListener(clHeure);
        spinnerS.addChangeListener(clHeure);

        panneau.add(creerLigne(boutonHeureSys, boutonHeureManu));
        panneau.add(panneauHeureManu);
        return panneau;
    }

    // ===== SAUVEGARDE =====

    private JPanel creerSectionSauvegarde() {
        JPanel panneau = creerPanneauGroupe("Fichier");

        champFichier = new JTextField("montre.properties");
        champFichier.setFont(new Font("Monospaced", Font.PLAIN, 11));
        champFichier.setPreferredSize(new Dimension(130, 22));
        champFichier.setBackground(new Color(70, 70, 70));
        champFichier.setForeground(Color.WHITE);
        champFichier.setCaretColor(Color.WHITE);

        JButton boutonParcourir = creerBouton("...");
        boutonParcourir.setPreferredSize(new Dimension(32, 22));
        boutonParcourir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("montre.properties"));
                if (fc.showSaveDialog(SwingUtilities.getWindowAncestor(PanneauControle.this)) == JFileChooser.APPROVE_OPTION) {
                    champFichier.setText(fc.getSelectedFile().getAbsolutePath());
                }
            }
        });

        JButton boutonSauvegarder = creerBouton("Sauvegarder");
        boutonSauvegarder.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Sauvegarde.sauvegarder(montre, champFichier.getText());
                    JOptionPane.showMessageDialog(PanneauControle.this,
                            "Montre sauvegardée !", "OK", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(PanneauControle.this,
                            "Erreur lors de la sauvegarde :\n" + ex.getMessage(),
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // chargement robuste via remplacerMontre()
        JButton boutonCharger = creerBouton("Charger");
        boutonCharger.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Montre montreChargee = Sauvegarde.charger(champFichier.getText());
                    //un seul point de mise à jour centralisé
                    fenetre.remplacerMontre(montreChargee);
                    JOptionPane.showMessageDialog(PanneauControle.this,
                            "Montre chargée !", "OK", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    //message clair, le programme ne plante pas
                    JOptionPane.showMessageDialog(PanneauControle.this,
                            "Impossible de charger le fichier :\n" + ex.getMessage(),
                            "Erreur de chargement", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panneau.add(creerLigne(champFichier, boutonParcourir));
        panneau.add(creerLigne(boutonSauvegarder, boutonCharger));
        return panneau;
    }

    // ===== SYNCHRONISATION =====

    public void rafraichirControles() {
        enCoursDeRafraichissement = true;

        boutonRonde.setSelected(montre.getFormeBoitier().equals(Montre.FORME_RONDE));
        boutonCarree.setSelected(montre.getFormeBoitier().equals(Montre.FORME_CARREE));

        // FONCTIONNALITÉ 5 : taille du boîtier
        spinnerTailleBoitier.setValue(montre.getTailleBoitier());
        sliderTailleBoitier.setValue(montre.getTailleBoitier());

        boutonAnalogique.setSelected(montre.getModeAffichage().equals(Montre.MODE_ANALOGIQUE));
        boutonNumerique.setSelected(montre.getModeAffichage().equals(Montre.MODE_NUMERIQUE));

        // FONCTIONNALITÉ 6 : police numérique
        comboPoliceNumerique.setSelectedItem(montre.getPoliceNumerique());
        spinnerTaillePolice.setValue(montre.getTaillePoliceNumerique());

        synchroniserCombo(comboCouleurFond, montre.getCouleurFond());
        apercuFond.setBackground(montre.getCouleurFond());
        caseDegrade.setSelected(montre.isDegrade());
        synchroniserCombo(comboCouleurDegrade, montre.getCouleurDegrade2());
        apercuDegrade.setBackground(montre.getCouleurDegrade2());
        comboCouleurDegrade.setEnabled(montre.isDegrade());
        apercuDegrade.setEnabled(montre.isDegrade());
        synchroniserCombo(comboCouleurAiguilles, montre.getCouleurAiguilles());
        apercuAiguilles.setBackground(montre.getCouleurAiguilles());
        sliderTailleAiguilles.setValue(montre.getTailleAiguilles());

        synchroniserCombo(comboCouleurContour, montre.getCouleurContour());
        apercuContour.setBackground(montre.getCouleurContour());
        synchroniserCombo(comboCouleurTexte, montre.getCouleurTexte());
        apercuTexte.setBackground(montre.getCouleurTexte());

        // mettre à jour le label de l'image après chargement
        String chemin = montre.getCheminImageFond();
        caseFondEcran.setSelected(montre.isImageFondActive());
        if (chemin != null && !chemin.isEmpty()) {
            String nom = new File(chemin).getName();
            if (nom.length() > 22) nom = nom.substring(0, 19) + "…";
            labelFichierImage.setText(nom);
        } else {
            labelFichierImage.setText("Aucune image");
        }

        synchroElement("batterie",        caseBatterie);
        synchroElement("rythmeCardiaque", caseRythme);
        synchroElement("date",            caseDate);
        synchroElement("secondes",        caseSecondes);
        synchroElement("temperature",     caseTemperature);

        Batterie bat = (Batterie) montre.getElement("batterie");
        if (bat != null) {
            spinnerNiveauBat.setValue(bat.getNiveau());
            spinnerBatX.setValue(bat.getPosX());
            spinnerBatY.setValue(bat.getPosY());
            apercuBatterie.setBackground(bat.getCouleurElement());
            synchroniserCombo(comboCouleurBat, bat.getCouleurElement());
        }

        RythmeCardiaque rc = (RythmeCardiaque) montre.getElement("rythmeCardiaque");
        if (rc != null) {
            spinnerBpm.setValue(rc.getBpm());
            spinnerRythmeX.setValue(rc.getPosX());
            spinnerRythmeY.setValue(rc.getPosY());
            apercuRythme.setBackground(rc.getCouleurElement());
            synchroniserCombo(comboCouleurRythme, rc.getCouleurElement());
        }

        DateElement de = (DateElement) montre.getElement("date");
        if (de != null) {
            spinnerDateX.setValue(de.getPosX());
            spinnerDateY.setValue(de.getPosY());
            comboFormatDate.setSelectedIndex(
                DateElement.FORMAT_COURT.equals(de.getFormat())  ? 0 :
                DateElement.FORMAT_LONG.equals(de.getFormat())   ? 1 : 2
            );
            apercuDate.setBackground(de.getCouleurElement());
            synchroniserCombo(comboCouleurDate, de.getCouleurElement());
        }

        Secondes sec = (Secondes) montre.getElement("secondes");
        if (sec != null) {
            comboModeSecondes.setSelectedIndex(
                Secondes.MODE_TROTTEUSE.equals(sec.getMode())   ? 0 :
                Secondes.MODE_NUMERIQUE.equals(sec.getMode())   ? 1 : 2
            );
            spinnerSecondesX.setValue(sec.getPosX());
            spinnerSecondesY.setValue(sec.getPosY());
            apercuSecondes.setBackground(sec.getCouleurElement());
            synchroniserCombo(comboCouleurSecondes, sec.getCouleurElement());
        }

        Temperature temp = (Temperature) montre.getElement("temperature");
        if (temp != null) {
            spinnerTempValeur.setValue(temp.getValeur());
            comboUniteTemp.setSelectedItem(temp.getUnite());
            spinnerTempX.setValue(temp.getPosX());
            spinnerTempY.setValue(temp.getPosY());
            apercuTemperature.setBackground(temp.getCouleurElement());
            synchroniserCombo(comboCouleurTemp, temp.getCouleurElement());
        }

        // États activé/désactivé des spinners
        spinnerNiveauBat.setEnabled(caseBatterie.isSelected());
        spinnerBatX.setEnabled(caseBatterie.isSelected());
        spinnerBatY.setEnabled(caseBatterie.isSelected());

        spinnerBpm.setEnabled(caseRythme.isSelected());
        spinnerRythmeX.setEnabled(caseRythme.isSelected());
        spinnerRythmeY.setEnabled(caseRythme.isSelected());

        comboFormatDate.setEnabled(caseDate.isSelected());
        spinnerDateX.setEnabled(caseDate.isSelected());
        spinnerDateY.setEnabled(caseDate.isSelected());

        comboModeSecondes.setEnabled(caseSecondes.isSelected());
        spinnerSecondesX.setEnabled(caseSecondes.isSelected());
        spinnerSecondesY.setEnabled(caseSecondes.isSelected());

        spinnerTempValeur.setEnabled(caseTemperature.isSelected());
        comboUniteTemp.setEnabled(caseTemperature.isSelected());
        spinnerTempX.setEnabled(caseTemperature.isSelected());
        spinnerTempY.setEnabled(caseTemperature.isSelected());

        // Heure
        boutonHeureSys.setSelected(!montre.isHeureManuelle());
        boutonHeureManu.setSelected(montre.isHeureManuelle());
        spinnerH.setValue(montre.getHeureFixee());
        spinnerM.setValue(montre.getMinuteFixee());
        spinnerS.setValue(montre.getSecondeFixee());
        activerPanneau(panneauHeureManu, montre.isHeureManuelle());

        enCoursDeRafraichissement = false;
        mettreAJourInfoSecondes();
    }

    public void rafraichirHeureManuelleAffichee() {
        if (!montre.isHeureManuelle()) return;
        enCoursDeRafraichissement = true;
        spinnerH.setValue(montre.getHeureFixee());
        spinnerM.setValue(montre.getMinuteFixee());
        spinnerS.setValue(montre.getSecondeFixee());
        enCoursDeRafraichissement = false;
    }

    // ===== MÉTHODES UTILITAIRES =====

    private void synchroElement(String nom, JCheckBox caseCocher) {
        ElementMontre elem = montre.getElement(nom);
        if (elem != null) caseCocher.setSelected(elem.isVisible());
    }

    private void synchroniserCombo(JComboBox<String> combo, Color cible) {
        for (Map.Entry<String, Color> entry : palette.entrySet()) {
            if (entry.getValue().equals(cible)) {
                combo.setSelectedItem(entry.getKey());
                return;
            }
        }
    }

    private void ajouterListeursPosition(final JSpinner spinX, final JSpinner spinY, final String nomElem) {
        spinX.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                ElementMontre elem = montre.getElement(nomElem);
                if (elem != null) {
                    elem.setPosX((Integer) spinX.getValue());
                    panneauMontre.repaint();
                }
            }
        });
        spinY.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                ElementMontre elem = montre.getElement(nomElem);
                if (elem != null) {
                    elem.setPosY((Integer) spinY.getValue());
                    panneauMontre.repaint();
                }
            }
        });
    }

    private Color getCouleurCombo(JComboBox<String> combo) {
        Color c = palette.get((String) combo.getSelectedItem());
        return c != null ? c : Color.WHITE;
    }

    // ----- constructeurs de widgets -----

    private JPanel creerPanneauGroupe(String titre) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(new Color(55, 55, 55));
        TitledBorder bordure = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(120, 120, 120)),
            titre, TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 11), new Color(200, 200, 200)
        );
        p.setBorder(bordure);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private JPanel creerLigne(Component... composants) {
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        ligne.setBackground(new Color(55, 55, 55));
        for (Component c : composants) ligne.add(c);
        return ligne;
    }

    private JComboBox<String> creerComboPalette() {
        JComboBox<String> combo = new JComboBox<>(palette.keySet().toArray(new String[0]));
        combo.setFont(new Font("Arial", Font.PLAIN, 11));
        combo.setBackground(new Color(70, 70, 70));
        combo.setForeground(Color.WHITE);
        combo.setPreferredSize(new Dimension(110, 22));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean hasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, hasFocus);
                label.setFont(new Font("Arial", Font.PLAIN, 11));
                label.setBackground(isSelected ? new Color(80, 100, 160) : new Color(70, 70, 70));
                label.setForeground(Color.WHITE);
                if (value instanceof String) {
                    Color tmp = palette.get((String) value);
                    final Color c = tmp != null ? tmp : Color.GRAY;
                    label.setIcon(new Icon() {
                        @Override
                        public void paintIcon(Component comp, Graphics g, int x, int y) {
                            g.setColor(c);
                            g.fillRect(x, y, 14, 14);
                            g.setColor(Color.DARK_GRAY);
                            g.drawRect(x, y, 14, 14);
                        }
                        @Override public int getIconWidth()  { return 16; }
                        @Override public int getIconHeight() { return 16; }
                    });
                }
                return label;
            }
        });
        return combo;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Arial", Font.PLAIN, 11));
        combo.setBackground(new Color(70, 70, 70));
        combo.setForeground(Color.WHITE);
    }

    private JLabel creerApercuCouleur(Color c) {
        JLabel apercu = new JLabel();
        apercu.setPreferredSize(new Dimension(18, 18));
        apercu.setOpaque(true);
        apercu.setBackground(c);
        apercu.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return apercu;
    }

    private JSpinner creerSpinner(int valeur, int min, int max, int pas) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(valeur, min, max, pas));
        spinner.setFont(new Font("Arial", Font.PLAIN, 11));
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setColumns(3);
        return spinner;
    }

    private JCheckBox creerCaseCocher(String texte) {
        JCheckBox caseCocher = new JCheckBox(texte);
        styleCaseCocher(caseCocher);
        caseCocher.setSelected(true);
        return caseCocher;
    }

    private JLabel labelStyle(String texte) {
        JLabel label = new JLabel(texte);
        label.setForeground(new Color(200, 200, 200));
        label.setFont(new Font("Arial", Font.PLAIN, 11));
        return label;
    }

    private JButton creerBouton(String texte) {
        JButton bouton = new JButton(texte);
        bouton.setFont(new Font("Arial", Font.PLAIN, 11));
        bouton.setBackground(new Color(70, 100, 150));
        bouton.setForeground(Color.WHITE);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return bouton;
    }

    private void styleRadio(JRadioButton bouton) {
        bouton.setFont(new Font("Arial", Font.PLAIN, 11));
        bouton.setBackground(new Color(55, 55, 55));
        bouton.setForeground(new Color(200, 200, 200));
    }

    private void styleCaseCocher(JCheckBox caseCocher) {
        caseCocher.setFont(new Font("Arial", Font.PLAIN, 11));
        caseCocher.setBackground(new Color(55, 55, 55));
        caseCocher.setForeground(new Color(200, 200, 200));
    }

    private void activerPanneau(JPanel panneau, boolean actif) {
        for (Component c : panneau.getComponents()) c.setEnabled(actif);
    }
}
