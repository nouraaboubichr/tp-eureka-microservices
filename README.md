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
<img width="632" height="597" alt="image" src="https://github.com/user-attachments/assets/fe211ca2-ee0f-44b5-b894-4a97c1875d76" />
<img width="624" height="570" alt="image" src="https://github.com/user-attachments/assets/5f3a83fa-7a15-4b6b-be1d-3d2e434aa89e" />
<img width="322" height="244" alt="image" src="https://github.com/user-attachments/assets/69f2beae-5360-4f4d-92f5-7df4f33bb287" />
<img width="172" height="130" alt="image" src="https://github.com/user-attachments/assets/f08a1887-2b24-4abf-8a6d-084550e422b7" />
<img width="632" height="86" alt="image" src="https://github.com/user-attachments/assets/42e4da45-1889-44b7-be08-0bf46802ca4b" />






