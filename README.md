# Système Distribué de Gestion Intelligente du Trafic Urbain

## Description
Ce projet réalise une plateforme distribuée de supervision urbaine permettant de collecter, traiter et visualiser en temps réel des données liées au **trafic**, à la **pollution**, au **bruit** et aux **incidents détectés par caméra**.

Le système couvre quatre zones :
- Centre
- Agdal
- Hay Riad
- Souissi

L’architecture repose sur plusieurs technologies distribuées et un tableau de bord web interactif.

---

## Objectifs du projet
Ce mini-projet a pour objectif de :

- simuler des **capteurs distribués** hétérogènes ;
- centraliser les données via un **service orchestrateur** ;
- diffuser les événements grâce à **Apache Kafka** ;
- piloter des **actionneurs** ;
- afficher l’état global du système sur un **dashboard React** en temps réel.

---

## Technologies utilisées

### Capteurs distribués
- **JAX-WS / SOAP** : flux de véhicules
- **JAX-RS / REST** : pollution
- **Java RMI** : caméra intelligente
- **Socket TCP** : niveau sonore

### Communication et traitement
- **Apache Kafka** : bus d’événements
- **Java** : orchestrateur central
- **WebSocket** : backend du dashboard

### Actionneurs et visualisation
- **JAX-RPC / Java RPC** : actionneur des feux
- **React + Vite + Recharts** : interface web temps réel

### Outils
- **Maven multi-modules**
- **Git / GitHub**
- **CSV** pour l’archivage des événements

---

## Structure du projet

```bash
systdist-main/
|-- pom.xml
|-- 1-common-models/
|   `-- src/main/java/ma/um5/smartcity/models/
|-- 2-sensors/
|   |-- sensor-flux-ws/
|   |-- sensor-poll-rest/
|   |-- sensor-camera-rmi/
|   `-- sensor-noise-tcp/
|-- 3-actuators/
|   `-- traffic-light-controller/
|       |-- TrafficLightKafkaConsumer.java
|       |-- EnvironnementActuator.java
|       |-- ServeurTrafficLightRPC.java
|       |-- Dashbord/WebDashboardBackend.java
|       `-- storage/DataLakeArchiver.java
|-- 4-central-service/
|   |-- clients/
|   |-- engine/SmartCityOrchestrator.java
|   `-- kafka/KafkaDataProducer.java
|-- smartcity-dashboard/
|   |-- package.json
|   `-- src/App.jsx
|-- scripts/start-project.ps1
|-- docker/docker-compose.yml
`-- archives_smartcity.csv
