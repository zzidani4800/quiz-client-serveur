# Quiz client-serveur (Java SE)

Application de quiz en Java SE : serveur avec sockets, clients Swing,
et interface d'administration du prof via RMI.

## Structure
- `modele/` : Question, Quiz, Score, GestionDonnees
- `reseau/` : ServerQuiz, ClientHandler, ClientReseau
- `rmi/` : GestionQuiz, GestionQuizImpl
- `interface/` : ProfFrame, ClientFrame