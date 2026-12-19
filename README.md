# Application de quiz client-serveur en Java SE

Application de quiz écrite en Java standard, sans bibliothèque externe. Les étudiants répondent aux quiz depuis une interface Swing. Le serveur communique avec les clients par sockets, tandis que l’interface du professeur gère les quiz et consulte les résultats par RMI.

## Fonctionnalités

### Côté étudiant
- Se connecter au serveur avec son nom.
- Choisir un quiz, répondre aux questions et recevoir son score final.

### Côté professeur
- Créer un quiz.
- Ajouter une question avec quatre réponses et choisir la bonne réponse dans une liste.
- Supprimer une question ou un quiz, après confirmation.
- Afficher les quiz, leurs questions et les scores enregistrés.
- Consulter le classement des participants.

### Côté serveur
- Accepter plusieurs clients, avec un thread par connexion.
- Calculer les scores côté serveur.
- Sauvegarder les quiz et les scores par sérialisation Java.

## Technologies

- Java SE (JDK 8 ou plus récent)
- Swing pour les interfaces graphiques
- `java.net` pour les sockets
- `java.rmi` pour l’administration à distance
- `java.io` et `ObjectOutputStream` / `ObjectInputStream` pour la sérialisation

Aucune dépendance externe n’est nécessaire.

## Organisation du code

```text
src/
├── client/      # Interface Swing de l’étudiant
├── model/       # Question, Quiz, Score et DonneesQuiz
├── network/     # Serveur socket et échanges avec les clients
├── prof/        # Interface Swing du professeur
├── rmi/         # Interface RMI et son implémentation
└── storage/     # Chargement, sauvegarde et affichage des données
```

## Compilation et lancement

Ouvrez PowerShell à la racine du projet. Vérifiez que le JDK est installé avec `java -version` et `javac -version`.

### 1. Compiler toutes les classes

```powershell
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force out | Out-Null
javac -d out $sources
```

### 2. Démarrer le serveur

Dans un premier terminal PowerShell, toujours depuis la racine du projet :

```powershell
java -cp out network.ServerQuiz
```

Gardez ce terminal ouvert. Le serveur utilise le port `5000` pour les sockets et crée le registre RMI sur le port `1099`.

### 3. Ouvrir les interfaces

Dans chacun de deux autres terminaux, depuis la même racine du projet, lancez une commande :

```powershell
java -cp out prof.ProfFrame
```

```powershell
java -cp out client.ClientFrame
```

Le serveur doit être démarré avant les interfaces. L’interface du professeur contacte RMI sur `localhost`; le client étudiant contacte le serveur socket sur `localhost`. Pour utiliser l’application sur plusieurs ordinateurs, il faudra remplacer `localhost` par l’adresse IP du serveur dans le client et l’interface professeur, et autoriser les ports dans le pare-feu.

## Sauvegarde des données

Le serveur charge les données au démarrage et les enregistre automatiquement après les modifications du professeur et après chaque quiz terminé. Il effectue également une sauvegarde à son arrêt normal.

Le fichier `quiz-data.ser` est créé dans le dossier courant à partir duquel le serveur est lancé. C’est un fichier binaire Java : ne l’ouvrez pas comme un fichier texte. Pour consulter son contenu dans la console, lancez :

```powershell
java -cp out storage.AfficherDonnees
```

Si le fichier n’existe pas au premier démarrage, le serveur crée un quiz de démonstration.

## Arrêter le serveur

Dans le terminal qui exécute le serveur, appuyez sur `Ctrl+C`. Cela arrête le serveur et déclenche la sauvegarde de fermeture.

## Données locales et dépôt GitHub

`quiz-data.ser` contient les quiz et les résultats enregistrés localement. Il n’est pas nécessaire de le publier pour partager le code : chaque personne peut créer ses propres données en exécutant le serveur. Le fichier est ignoré par Git.
