# Simulateur de montre connectée (Java, Swing)

Projet universitaire (Licence 3 Informatique, Université de Picardie Jules Verne).

Application graphique de **personnalisation d'un écran de montre connectée** : fond, affichage analogique ou numérique, date, secondes, batterie, rythme cardiaque, température. L'heure utilisée est celle de l'ordinateur ou une heure simulée.

## Points techniques

- **Architecture orientée objet extensible** : classe abstraite `ElementMontre` et **registre de fabriques** (`RegistreElements`, patron *Factory*) : on ajoute un nouvel élément à afficher sans modifier le code existant.
- **Interface graphique** en Java Swing (fenêtre, panneau de la montre, panneau de contrôle).
- **Sauvegarde et rechargement** de la configuration d'une montre dans un fichier `.properties` (classe `Sauvegarde`).
- Environ 2 900 lignes de code Java.

## Compilation et lancement

```bash
javac *.java
java Main
```

## Compétences mises en œuvre

Java · Swing · programmation orientée objet (héritage, abstraction, polymorphisme) · design patterns · persistance dans un fichier `.properties`
