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

![img_5.png](img_5.png)

## 6. Beneficiary Service (question 3)

Ce microservice gère les bénéficiaires (id, nom, prénom, RIB, type de personne physique ou morale) avec **CQRS** et **Event Sourcing** :

- **Command** : `BeneficiaryAggregate` traite les commandes `CreateBeneficiaryCommand` et `UpdateBeneficiaryCommand` et publie `BeneficiaryCreatedEvent` et `BeneficiaryUpdatedEvent`, conservés dans Axon Server.
- **Query** : un `EventHandler` met à jour la base de lecture H2 ; les requêtes permettent de lister, rechercher par nom et consulter un bénéficiaire.

**Règles métier :** nom, prénom et type obligatoires ; RIB vérifié par une méthode privée qui simule la réponse d'un service REST de validation (24 chiffres et clé de contrôle modulo 97). Un RIB invalide est refusé avec une erreur 400.

### Tests
![img_6.png](img_6.png)
![img_16.png](img_16.png)
![img_7.png](img_7.png)
![img_8.png](img_8.png)
![img_9.png](img_9.png)
![img_10.png](img_10.png)
![img_11.png](img_11.png)
![img_12.png](img_12.png)
![img_13.png](img_13.png)
![img_14.png](img_14.png)
![img_15.png](img_15.png)

### 6.6 Microservice Virements (port 8082)

Le service gère les virements selon CQRS et Event Sourcing. Le côté Command porte les règles
métier dans `TransferAggregate`. Le côté Query alimente une base H2 à partir des événements.

**Règles à la création :** bénéficiaire, type et RIB débité (24 chiffres) obligatoires ; montant
strictement supérieur à 100 DH ; solde suffisant, vérifié par la méthode privée
`hasSufficientBalance` qui simule un service REST de comptes. Un virement accepté est créé à
l'état `PENDING`.

**Transitions autorisées :** `PENDING` vers `EXECUTED`, `REJECTED` ou `CANCELED`. Ces trois
états sont finaux. Toute autre transition est refusée (400).

**Endpoints :**
- POST `/api/transfers/commands/create`
- PUT `/api/transfers/commands/change-state/{id}?state=...`
- GET `/api/transfers/queries/all?state=&beneficiaryId=`
- GET `/api/transfers/queries/{id}`

**Tests :** 21 tests unitaires (`TransferAggregateTest`, AggregateTestFixture d'Axon) et un fichier
`test-transfers.http` pour les tests d'intégration.

![img_32.png](img_32.png)
![img_33.png](img_33.png)
![img_17.png](img_17.png)
![img_18.png](img_18.png)
![img_19.png](img_19.png)
![img_20.png](img_20.png)
![img_21.png](img_21.png)
![img_22.png](img_22.png)
![img_23.png](img_23.png)
![img_24.png](img_24.png)
![img_25.png](img_25.png)
![img_26.png](img_26.png)
![img_27.png](img_27.png)
![img_28.png](img_28.png)
![img_29.png](img_29.png)
![img_30.png](img_30.png)
![img_31.png](img_31.png)


## Chat-bot-service (assistant IA avec MCP)

Le chat-bot-service (port 8083) est un assistant conversationnel basé sur un modèle d'IA (OpenAI). Il répond aux questions sur les bénéficiaires et les virements en interrogeant uniquement la partie lecture des services métier, grâce au protocole MCP (Model Context Protocol).

Le beneficiary-service et le transfer-service exposent chacun un serveur MCP (chemin /mcp) avec des outils en lecture seule. Le chatbot est client MCP : il découvre ces outils et le modèle choisit celui à appeler selon la question. Aucune commande de création ou de modification n'est accessible à l'IA.

La clé API OpenAI est lue dans la variable d'environnement OPENAI_API_KEY, elle n'est jamais écrite dans le dépôt.


## Interface web (React)

L'interface web est une application React en TypeScript (Vite), située dans le dossier `frontend`. Elle communique uniquement avec la gateway (http://localhost:9999/api), qui route les requêtes vers les microservices.

L'onglet Bénéficiaires affiche des cartes de synthèse (total, personnes physiques, personnes morales), un formulaire de création et de modification, une recherche par nom ou prénom, et la liste des bénéficiaires avec un badge selon le type.

Lancement : `cd frontend`, `npm install`, puis `npm run dev` (http://localhost:5173).

![img_34.png](img_34.png)