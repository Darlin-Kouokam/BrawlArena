# 🎮 Projet Java - Brawler Arena

## 👥 Auteurs
Groupe : D122
- g62368 Solam
- g62415 Darlin

## 📌 Description du Projet
Brawler Arena est une application Java inspirée de Brawl Stars qui permet de :

- 📸 Scanner des cartes de Brawlers via OCR (Tesseract).
- 🧑‍🤝‍🧑 Créer une équipe de 2 Brawlers pour affronter un adversaire.
- ⚔️ Lancer un combat interactif, avec choix entre attaque ou attaque spéciale.
- 🔁 Changer de Brawler en cours de match pour adapter sa stratégie.
- 🗂️ Consulter l'historique des matchs, avec statistiques détaillées.
- 🎨 Profiter d'une interface moderne en JavaFX avec transitions et animations.

## 🔄 Fonctionnement global

### 🏁 À l'ouverture de l'application :
- Vous pouvez scanner des cartes de Brawlers (jusqu'à 3 à la fois).
- Ou consulter l'historique des combats précédents.

### 👥 Une équipe de 2 Brawlers est constituée à partir des Brawlers scannés.
- Vous pouvez confirmer votre sélection ou scanner à nouveau.

### ⚔️ Le combat se déroule ensuite :
- Les joueurs peuvent attaquer ou utiliser une attaque spéciale.
- Il est possible de changer de Brawler pendant le match.
- Le jeu affiche des animations et effets pour chaque action.

### 🏆 À la fin du combat :
- Le vainqueur est désigné automatiquement.
- Le match est sauvegardé dans la base SQLite (score, date, équipe).

## 🧱 Diagramme de Classe
Le schéma ci-dessous présente les principales entités du modèle :

[Emplacement pour le diagramme de classe]

## 🧩 Architecture de l'application
L'application suit le modèle MVC (Modèle - Vue - Contrôleur) :

- **Model** : contient les entités métier (Brawler, Team, Match, etc.).
- **View** : interface utilisateur en FXML (accueil, scan, arène, historique…).
- **Controller** : logique d'interaction et transitions (ScanController, ArenaController, etc.).

## 🧪 Plan de Tests Fonctionnels

### 📸 Tests OCR

| ID | Description | Entrée | Résultat attendu |
|----|-------------|--------|------------------|
| OCR-1 | Scan de Brawlers | Image avec 3 cartes | Extraction des données et affichage |
| OCR-2 | Re-scan via bouton | Clic utilisateur | Nouvelles cartes scannées |
| OCR-3 | Image illisible | Image floue ou sombre | Message d'erreur, pas de sauvegarde |

### 👥 Tests Équipe

| ID | Description | Entrée | Résultat attendu |
|----|-------------|--------|------------------|
| TEAM-1 | Choix de 2 Brawlers valides | Brawlers reconnus | Équipe validée |
| TEAM-2 | Sélection incomplète | Moins de 2 Brawlers | Confirmation désactivée ou message d'erreur |
| TEAM-3 | Réinitialisation de la sélection | Clic bouton "Vider" | Sélection réinitialisée |

### ⚔️ Tests Combat

| ID | Description | Action | Résultat attendu |
|----|-------------|--------|------------------|
| BATTLE-1 | Déroulement du combat | Cliquer sur "Jouer" | Affichage animation + interface combat |
| BATTLE-2 | Attaque | Clic sur bouton "Attaque" | Animation + réduction de vie adverse |
| BATTLE-3 | Attaque spéciale | Clic sur bouton "Spécial" | Dégâts élevés + effets visuels |
| BATTLE-4 | Switch de Brawler | Appel méthode switch | Brawler actif changé |
| BATTLE-5 | Fin de match | Un joueur tombe à 0 HP | Affichage du gagnant + enregistrement |

### 🗂️ Tests Base de Données

| ID | Description | Action | Résultat attendu |
|----|-------------|--------|------------------|
| DB-1 | Sauvegarde de match | Fin d'un combat | Match enregistré avec score, date, équipe |
| DB-2 | Historique affiché | Clic "Voir historique" | Liste triée avec détails des anciens matchs |

## 📆 Planning hebdomadaire

### ✅ Semaine 1

| Membre | Tâches |
|--------|--------|
| Tous | Analyse des besoins + planification globale |
| Solam | Étude de l'OCR + test Tesseract |
| Darlin | Initialisation du projet + structure SQLite + UML |

### ✅ Semaine 2

| Membre | Tâches |
|--------|--------|
| Solam | Intégration OCR + ScanController |
| Darlin | Création des entités et DAO / Repository |

### ✅ Semaine 3

| Membre | Tâches |
|--------|--------|
| Solam | Création vues FXML (Scan, Combat, Menu) |
| Darlin | Gestion de la création d'équipe et enregistrement de match |

### ✅ Semaine 4

| Membre | Tâches |
|--------|--------|
| Solam | Implémentation des animations de combat |
| Darlin | Vue Historique + transition + système de score |

### ✅ Semaine 5

| Membre | Tâches |
|--------|--------|
| Solam | Nettoyage OCR + mise en forme du projet |
| Darlin | Finalisation tests + README + corrections |

## 🚀 Installation et Lancement

Cloner le projet :
```bash
git clone <lien_du_projet>
```

Lancer l'application :
```bash
mvn clean javafx:run
```

☑️ Assurez-vous que JavaFX est bien configuré dans votre projet et que le dossier tessdata est accessible.

## 🐞 Problèmes connus

- 📸 Les scans échouent si les cartes sont floues, mal cadrées ou très sombres.
- 🔄 Le changement de scène peut provoquer des erreurs si les fichiers FXML sont introuvables ou mal chargés.
- 🕹️ Des ralentissements peuvent survenir pendant les transitions animées si l'utilisateur clique trop rapidement.
- 📊 Les données de l'historique utilisent parfois des valeurs simulées (démo) au lieu des vraies données en base.
- 🧪 Aucun contrôle avancé n'est prévu pour valider les dimensions ou la qualité des images scannées.

## ✅ Projet finalisé

Le projet Brawler Arena est complet et fonctionnel.
Il intègre avec succès :

- 🔍 OCR Tesseract pour la reconnaissance d'image
- 🧩 Une structure MVC claire et maintenable
- ⚙️ Une base SQLite avec persistance des données
- 🎮 Un système de combat fluide
- 💡 Une expérience immersive et personnalisée pour l'utilisateur

Merci pour votre lecture 🙌