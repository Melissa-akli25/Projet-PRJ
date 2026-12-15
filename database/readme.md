# Initialisation manuelle de MySQL

La base `miage_connect` est initialisée avec les scripts SQL du dépôt, dans cet ordre :

1. `migrations/miage_connect_f1.sql` crée la base ainsi que les tables de F1 (universités, formations, étudiants, matières et compétences).
2. `migrations/miage_connect_f2.sql` sélectionne `miage_connect` et crée la table `cours` utilisée par F2.

Ces scripts doivent être exécutés manuellement sur une instance MySQL 8 avec un compte autorisé à créer la base et ses tables. Le backend se connecte ensuite à la base existante avec les paramètres de `backend/src/main/resources/application.properties` et le mot de passe fourni par `DB_PASSWORD`.

Hibernate est configuré avec `spring.jpa.hibernate.ddl-auto=none` : il ne crée ni ne met à jour le schéma au démarrage. Toute évolution du schéma doit être préparée et appliquée explicitement avec un script SQL revu par l'équipe. Les scripts `CREATE ... IF NOT EXISTS` servent à l'initialisation ; ils ne modifient pas une table déjà présente pour la faire évoluer.
