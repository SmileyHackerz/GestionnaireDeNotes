# Gestionnaire de Notes — Application Android

Application Android native en Java permettant de créer, organiser et gérer des notes colorées avec persistance locale, recherche, favoris, tri, suppression et partage.

## Stack technique

- Langage : Java
- Architecture : MVVM (Model – View – ViewModel)
- Persistance : Room (au-dessus de SQLite)
- UI : RecyclerView, Material Components, ConstraintLayout
- Asynchronisme : LiveData + ExecutorService

## Architecture du projet

```
com.example.myapplication
├── model/        → Note.java (entité Room)
├── data/         → NoteDao.java, NoteDatabase.java, NoteRepository.java
├── viewmodel/    → NoteViewModel.java
└── ui/           → MainActivity.java, NoteActivity.java, NoteAdapter.java
```

Chaque couche ne communique qu'avec celle juste en dessous (UI → ViewModel → Repository → DAO → base SQLite), ce qui sépare clairement les responsabilités.

## Fonctionnalités

### Cahier des charges (barème de base)

- [x] Création de note (titre, contenu, couleur)
- [x] Modification de note (formulaire pré-rempli)
- [x] Recherche par titre, en temps réel
- [x] Filtrage des favoris
- [x] Favoris par double clic
- [x] 6 couleurs obligatoires : Gris, Vert, Rouge, Bleu, Jaune, Orange
- [x] Persistance locale (Room / SQLite), conservée après fermeture de l'application

### Fonctionnalités bonus

- [x] Suppression d'une note — appui long avec confirmation, ou glissement (swipe) avec possibilité d'annuler
- [x] Tri des notes — plus récent, plus ancien, ou alphabétique
- [x] Compteur de notes — affiché et mis à jour automatiquement selon les filtres actifs
- [x] Mode sombre — bouton dans l'application, et suit aussi le thème du téléphone
- [x] Partage d'une note — via le menu de partage natif d'Android (WhatsApp, SMS, e-mail, etc.)
- [x] Amélioration de l'expérience utilisateur — transitions animées entre écrans, effet de surbrillance (ripple) au toucher, clavier qui s'ouvre automatiquement sur le titre, messages contextuels selon la situation

## Couleurs disponibles

| Couleur | Code hexadécimal |
| ------- | ---------------- |
| Gris    | #828282          |
| Vert    | #219653          |
| Rouge   | #EB5757          |
| Bleu    | #2F80ED          |
| Jaune   | #F2C94C          |
| Orange  | #F2994A          |

## Lancer le projet

1. Ouvrir le dossier du projet dans Android Studio.
2. Synchroniser Gradle (Room nécessite l'annotationProcessor, déjà configuré).
3. Lancer l'application sur un émulateur ou un appareil physique (Android 7.0 / API 24 minimum).

## Guide de test, fonctionnalité par fonctionnalité

### 1. Création d'une note

Toucher le bouton "+" en bas à droite, choisir une couleur dans la palette, saisir un titre (obligatoire) et un contenu, puis toucher "Créer".
Résultat attendu : la note apparaît dans la liste avec la couleur choisie.

### 2. Validation du titre obligatoire

Essayer de créer une note sans titre.
Résultat attendu : un message d'erreur s'affiche, rien n'est enregistré.

### 3. Modification d'une note

Toucher une note existante dans la liste.
Résultat attendu : le formulaire s'ouvre pré-rempli avec le titre, le contenu et la couleur d'origine. Modifier puis toucher "Modifier" pour enregistrer les changements.

### 4. Favoris par double clic

Double-toucher rapidement une note.
Résultat attendu : une étoile apparaît en haut à droite de la carte. Un second double-clic la retire.

### 5. Filtre Favoris

Toucher le bouton "Favoris" en haut de l'écran.
Résultat attendu : seules les notes favorites s'affichent, le bouton devient noir. Le retoucher affiche à nouveau toutes les notes.

### 6. Recherche par titre

Taper du texte dans la barre de recherche.
Résultat attendu : la liste se filtre en temps réel selon le titre saisi.

### 7. Tri des notes

Faire un appui long sur le bouton "Favoris".
Résultat attendu : un menu apparaît avec trois options — "Plus récent en premier", "Plus ancien en premier", "Alphabétique (A → Z)" — qui changent l'ordre d'affichage.

### 8. Suppression d'une note

Deux méthodes possibles :

- Appui long sur une carte, puis confirmer dans la boîte de dialogue.
- Glisser une carte vers la gauche ou la droite.

Résultat attendu : la note disparaît et un message "Note supprimée" apparaît en bas avec un bouton "Annuler" permettant de la restaurer.

### 9. Compteur de notes

Résultat attendu : le nombre affiché ("X note(s)") se met à jour automatiquement selon les filtres actifs (recherche, favoris).

### 10. Mode sombre

Toucher l'icône 🌙/☀️ en haut de l'écran pour basculer manuellement entre les thèmes.
Vérifier également que l'application suit le mode sombre du téléphone s'il est activé dans les paramètres système.

### 11. Partage d'une note

Toucher l'icône de partage sur une carte.
Résultat attendu : le menu de partage Android s'ouvre avec le titre et le contenu de la note pré-remplis.

### 12. Persistance locale

Créer plusieurs notes, fermer complètement l'application, puis la rouvrir.
Résultat attendu : toutes les notes (et leur statut favori) sont toujours présentes.

### 13. Expérience utilisateur

- Transition animée fluide à l'ouverture et à la fermeture de l'écran de création/modification.
- Effet de surbrillance (ripple) au toucher d'une carte.
- Le clavier s'ouvre automatiquement sur le champ titre à l'ouverture du formulaire.
- Messages contextuels selon la situation : "Aucune note pour l'instant", "Aucune note favorite", "Aucun résultat pour [recherche]".

## Auteurs

Mohamed Faye & Claude Abdoulaye Ndiaye — DUT2 Informatique, École Supérieure Polytechnique (ESP/UCAD), Dakar.
