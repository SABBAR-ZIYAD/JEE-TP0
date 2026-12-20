# TP 0 — JSP, Servlets et Hibernate

Application web Jakarta EE de gestion des utilisateurs et des produits. Les servlets délèguent les opérations à des DAO spécialisés qui réutilisent un contrat générique ; les vues JSP restent sous `WEB-INF`.

## Exécution

Construire le fichier WAR avec `mvn package`, puis déployer `target/jakarta-mvc.war` sur Tomcat 10.1. Ouvrir `/jakarta-mvc/users` ou `/jakarta-mvc/products`.

H2 est utilisé par défaut. Pour MySQL, définir `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` dans l’environnement de Tomcat.
