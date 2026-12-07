# Examen Systèmes Distribués : Bénéficiaires et Virements

**Réalisé par :** Hafssa Miftah Idrissi

## 1. Présentation
Preuve de concept d'une application bancaire web permettant de gérer des bénéficiaires et des virements, avec une architecture de microservices CQRS et Event Sourcing.

**Technologies :** Java 21, Spring Boot 4.0.7, Spring Cloud, Axon Framework et Axon Server, H2, React

## 2. Architecture technique
(schéma ou description de la section 2)

## 3. Diagramme de classes
![img_1.png](img_1.png)

## 4. Structure du projet

Projet Maven multi-modules : un module par microservice, plus un module partagé.

| Module | Rôle | Port |
|---|---|---|
| commonApi | Commandes, événements, requêtes, DTOs et énumérations partagés | - |
| discovery-service | Annuaire des services (Eureka) | 8761 |
| config-service | Configuration centralisée | 8888 |
| gateway-service | Point d'entrée unique et routage | 9999 |
| beneficiary-service | Gestion des bénéficiaires (CQRS et Event Sourcing) | 8081 |
| transfer-service | Gestion des virements (CQRS et Event Sourcing) | 8082 |
| chat-bot-service | Assistant conversationnel via le protocole MCP | 8083 |

Infrastructure : Axon Server (interface 8024, gRPC 8124), lancé avec Docker.

## 5. Services techniques

### Discovery Service (Eureka)
Annuaire des microservices (port 8761). Chaque service s'y enregistre au démarrage et peut être retrouvé par son nom.

![img_2.png](img_2.png)

### Config Service
Serveur de configuration centralisée (port 8888, mode natif). Chaque microservice y récupère ses propriétés (port, base de données H2, connexion à Axon Server).

* http://localhost:8888/beneficiary-service/default
![img_3.png](img_3.png)
![img_4.png](img_4.png)


### Gateway Service
Point d'entrée unique (port 9999). Il redirige les requêtes vers les microservices grâce à Eureka et autorise les appels du frontend (CORS).

| Chemin | Microservice |
|---|---|
| `/api/beneficiaries/**` | Beneficiary Service |
| `/api/transfers/**` | Transfer Service |
| `/api/chat/**` | Chat-bot Service |

![Gateway](captures/gateway.png)