# TP – Architecture microservices : Eureka, Client, Gateway et Voiture

Projet Maven multi-module, Spring Boot 3.5.0, Spring Cloud 2025.0.0, Java 17+.
Les données de démonstration reprennent les exemples du TP et sont chargées dans les tables au premier démarrage.

## Architecture

```text
                    Eureka (8761)
                     /    |    \
                    /     |     \
Client HTTP -> Gateway   SERVICE-CLIENT    SERVICE-CAR
               :8888          :8081           :8082
                |                |               |
                |                v               v
                |         clientservicedb    carservicedb
                +-- /SERVICE-CLIENT/api/client
                +-- /SERVICE-CAR/api/car
SERVICE-CAR -- RestTemplate --> Gateway --> SERVICE-CLIENT
```

Chaque service métier possède sa propre base MySQL. Un identifiant client est stocké avec chaque voiture, sans relation JPA inter-bases.

## Installation

1. Installer Java 17 ou 21, Maven 3.9+ et MySQL 8+. Ouvrir le dossier racine dans IntelliJ IDEA comme projet Maven.
2. Démarrer MySQL sur le port 3306. Avec XAMPP/MySQL local, adapter DB_USER et DB_PASSWORD si nécessaire. Avec Docker : `docker compose up -d`. Le fichier Compose crée les deux bases et utilise le mot de passe local de démonstration `rootpass` ; définir DB_PASSWORD avant le démarrage des services métier.
3. Compiler : `mvn clean package`.
4. Lancer Eureka, Client, Gateway puis Voiture dans quatre terminaux :

```bash
java -jar eureka-server/target/eureka-server-1.0.0.jar
java -jar client-service/target/client-service-1.0.0.jar
java -jar gateway/target/gateway-1.0.0.jar
java -jar car-service/target/car-service-1.0.0.jar
```

Sous PowerShell, si vous utilisez Docker : `$env:DB_PASSWORD="rootpass"` dans les terminaux Client et Car avant de lancer leurs JAR.
Sous Bash : `export DB_PASSWORD=rootpass`.

Le profil facultatif `demo` permet de démarrer Client et Voiture sans MySQL grâce à deux bases H2 en mémoire :
`java -jar client-service/target/client-service-1.0.0.jar --spring.profiles.active=demo`.
Pour Car, utiliser la même option avec son JAR. Les exemples sont recréés à chaque démarrage de ce profil.

## Tests manuels

- Eureka : http://localhost:8761/
- Client direct : http://localhost:8081/api/client
- Client via Gateway : http://localhost:8888/SERVICE-CLIENT/api/client
- Client par identifiant : http://localhost:8888/SERVICE-CLIENT/api/client/1
- Voitures via Gateway : http://localhost:8888/SERVICE-CAR/api/car
- Voiture par identifiant : http://localhost:8888/SERVICE-CAR/api/car/1
- Voiture directe : http://localhost:8082/api/car/1
- Routes dynamiques : http://localhost:8888/actuator/gateway/routes

Créer un client depuis Postman : POST http://localhost:8888/SERVICE-CLIENT/api/client, Content-Type application/json, corps :
```json
{"nom":"Nadia TEST","age":25}
```
Réponse attendue : HTTP 201 Created et un identifiant attribué par MySQL.
Un identifiant inexistant retourne HTTP 404. Le service Voiture retourne client:null si le service Client ne peut pas répondre. Le script `python tests/smoke.py` exécute les tests (il crée un nouveau client fictif à chaque exécution).

## Corrections par rapport à l'énoncé

- Spring Cloud 2025.0.0 correspond à Spring Boot 3.5.0. La configuration Gateway utilise le préfixe `spring.cloud.gateway.server.webflux` et le starter WebFlux, sans Spring MVC.
- Les routes dynamiques sont auto-configurées, sans bean manuel redondant. Seules les routes des deux services métier sont publiées.
- `@EnableDiscoveryClient` est utilisé pour les clients Eureka.
- Le DTO Client du service Car utilise `@JsonAlias("nom")` pour alimenter son champ `name`. L'âge est un Float dans les deux services.
- Identifiants et âges sont validés pour la création de clients ; les erreurs 404 sont traitées distinctement.
- Paramètres configurables : DB_URL, DB_USER, DB_PASSWORD, EUREKA_URL, EUREKA_INSTANCE_IP, CLIENT_SERVICE_URL, LAB_SEED. Par défaut LAB_SEED=true ; pour une base réelle, utiliser LAB_SEED=false. Les jeux de données des deux bases supposent une base vierge et des IDs 1 à 3.
- Les instances enregistrent par défaut 127.0.0.1, cohérent avec les quatre processus locaux. En déploiement distribué, définir EUREKA_INSTANCE_IP avec l’adresse réellement joignable de chaque instance et EUREKA_URL/CLIENT_SERVICE_URL adaptés.
- Actuator Gateway en lecture seule. Ces configurations et mots de passe sont destinés à un TP local et non à la production. Ajouter authentification, TLS, autorisations et supervision pour un déploiement réel.

Documentation officielle : https://spring.io/blog/2025/05/29/spring-cloud-2025-0-0-is-abvailable/

## Vérifications réalisées

Les quatre modules ont été construits avec Maven (BUILD SUCCESS), puis les quatre JAR ont été exécutés avec Java 21 et MySQL Community Server 8.4.7. Les 11 validations HTTP fonctionnelles ont réussi. Les fichiers dans resultats/ contiennent les résultats de ces essais et la vérification SQL des deux bases. Les captures PNG ont été réalisées dans Chromium sur le serveur réellement exécuté (les pages ne sont pas des simulations). Les données sont fictives et destinées au TP. La livraison contient les sources; les fichiers JAR peuvent être reconstruits avec Maven selon les commandes ci-dessus.
