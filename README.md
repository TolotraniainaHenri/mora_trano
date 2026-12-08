# 🏠 MORA TRANO

### Plateforme web de recherche et de location de maisons à Madagascar

**Mora Trano** est une application web dynamique développée en Java. Elle a pour objectif de faciliter la recherche de maisons à louer à Madagascar en mettant en relation les clients et les propriétaires.

Grâce à une interface intuitive, une carte interactive et un système de réservation, la plateforme permet aux utilisateurs de découvrir des logements, de consulter leurs informations et de contacter directement leurs propriétaires.

---

## 📌 Sommaire

- [Présentation du projet](#-présentation-du-projet)
    
- [Objectifs](#-objectifs-du-projet)
    
- [Fonctionnalités](#-fonctionnalités)
    
- [Technologies utilisées](#-technologies-utilisées)
    
- [Architecture du projet](#-architecture-du-projet)
    
- [Installation et configuration](#-installation-et-configuration)
    
- [Lancement de l'application](#-lancement-de-lapplication)
    
- [Guide d'utilisation](#-guide-dutilisation)
    
- [Gestion des utilisateurs](#-gestion-des-utilisateurs)
    
- [Auteur](#-auteur)
    

---

## 📖 Présentation du projet

La recherche d'un logement à louer peut être difficile, notamment lorsqu'il est compliqué de connaître précisément sa localisation, son prix ou ses caractéristiques.

**Mora Trano** apporte une solution à ce problème en proposant une plateforme centralisée permettant de consulter les maisons disponibles à la location.

Les utilisateurs peuvent notamment :

- Rechercher des maisons selon différents critères.
    
- Visualiser leur emplacement sur une carte interactive.
    
- Consulter les informations et les photos des logements.
    
- Effectuer des demandes de réservation.
    
- Contacter directement les propriétaires.
    

La plateforme propose également un espace dédié aux propriétaires pour faciliter la gestion de leurs logements.

---

## 🎯 Objectifs du projet

Les principaux objectifs de Mora Trano sont :

- Simplifier la recherche de maisons à louer à Madagascar.
    
- Faciliter la mise en relation entre les clients et les propriétaires.
    
- Améliorer la visibilité géographique des logements.
    
- Faciliter les demandes de réservation.
    
- Proposer une gestion centralisée des maisons et des utilisateurs.
    
- Offrir une expérience utilisateur simple, moderne et accessible.
    

---

## ✨ Fonctionnalités

### 👤 Espace utilisateur (Client)

- Création d'un compte utilisateur.
    
- Authentification sécurisée.
    
- Consultation des maisons disponibles.
    
- Recherche de logements.
    
- Visualisation des maisons sur une carte interactive.
    
- Consultation des détails et des photos des maisons.
    
- Demande de réservation.
    
- Consultation de ses réservations.
    
- Contact avec les propriétaires.
    
- Gestion du profil personnel.
    

### 🏡 Espace propriétaire

- Création et gestion des annonces immobilières.
    
- Ajout et modification des informations des maisons.
    
- Gestion des photos des logements.
    
- Gestion des disponibilités.
    
- Consultation des demandes de réservation.
    
- Gestion des réservations.
    

### 🛡️ Espace administrateur

- Accès à un tableau de bord d'administration.
    
- Gestion des utilisateurs.
    
- Gestion des propriétaires.
    
- Gestion des maisons.
    
- Suivi des informations de la plateforme.
    

### 🗺️ Cartographie interactive

La plateforme intègre une carte interactive basée sur **Leaflet et OpenStreetMap**.

Elle permet notamment :

- De visualiser l'emplacement des maisons.
    
- De repérer les logements selon leur statut.
    
- De consulter les informations d'une maison directement depuis un marqueur.
    
- De faciliter la localisation des logements.
    

### 🔐 Authentification et récupération du mot de passe

- Inscription des utilisateurs.
    
- Connexion avec adresse e-mail et mot de passe.
    
- Gestion des rôles.
    
- Vérification du statut du compte.
    
- Récupération du mot de passe par code de vérification envoyé par e-mail.
    

---

## 🛠️ Technologies utilisées

Le projet est développé avec les technologies suivantes :

|Technologie|Utilisation|
|---|---|
|Java|Langage de programmation principal|
|JSP|Génération des interfaces web dynamiques|
|Jakarta Servlets|Gestion des requêtes HTTP|
|JDBC|Connexion et communication avec la base de données|
|MySQL|Système de gestion de base de données|
|HTML5|Structure des pages web|
|CSS3|Mise en forme et design|
|JavaScript|Interactivité côté client|
|Leaflet|Intégration de la carte interactive|
|OpenStreetMap|Données cartographiques|
|Apache Tomcat 10.0.27|Serveur d'applications web|

---

## 🏗️ Architecture du projet

Le projet suit une architecture organisée autour du modèle MVC (Model - View - Controller).

- **Model :** représente les données et les objets métier.
    
- **View :** contient les pages JSP utilisées pour afficher les interfaces.
    
- **Controller :** traite les requêtes des utilisateurs et assure la communication entre les vues et les modèles.
    
- **DAO :** centralise les opérations d'accès à la base de données.
    

### Organisation des packages Java

```
src/main/java/
└── mg/
    └── tranomora/
        ├── config/
        │   └── DBConnection.java
        │
        ├── controller/
        │   ├── AccueilServlet.java
        │   ├── LoginServlet.java
        │   └── ...
        │
        ├── dao/
        │   ├── UtilisateurDAO.java
        │   ├── MaisonDAO.java
        │   └── ...
        │
        └── model/
            ├── Utilisateur.java
            ├── Maison.java
            └── ...
```

### Organisation des ressources web

```
src/main/webapp/
│
├── assets/
│   ├── css/
│   ├── js/
│   └── image/
│
├── admin/
│
├── proprietaire/
│
├── utilisateur/
│   ├── dashboard.jsp
│   ├── utilisateur.css
│   └── utilisateur.js
│
├── WEB-INF/
│   └── lib 
│        ├── angus-activation-2.0.3.jar
│        ├── angus-mail-2.0.5.jar
│        ├── jakarta.activation-api-2.1.4
│        ├── jakarta.mail-api-2.1.5.jar
│        ├── jbcrypt-0.4.jar
│        └── mysql-connector-j-26.10.0.
│
├── index.jsp
├── login.jsp
├── inscription.jsp
└── ...
```

_Cette représentation présente l'organisation générale de l'application. Certains fichiers et dossiers peuvent varier selon les évolutions du projet._

---

## ⚙️ Installation et configuration

### 1. Prérequis

Avant de lancer le projet, assurez-vous de disposer des outils suivants :

- JDK compatible avec Apache Tomcat 10.0.27.
    
- Apache Tomcat 10.0.27.
    
- MySQL Server.
    
- Un environnement de développement Java, par exemple Eclipse IDE.
    
- MySQL Connector/J (pilote JDBC).
    
- Un navigateur web moderne.
    

### 2. Cloner le repository

Ouvrez un terminal et exécutez :

```
git clone https://github.com/TolotraniainaHenri/mora_trano.git
```

Accédez ensuite au dossier du projet :

```
cd mora_trano
```

### 3. Configurer la base de données

Démarrez MySQL et créez une base de données pour le projet.

Exemple :

```
CREATE DATABASE mora_trano;
```

Importez ensuite le script SQL de la base de données du projet, s'il est disponible.

### 4. Configurer la connexion MySQL

Ouvrez la classe :

```
mg.tranomora.config.DBConnection.java
```

Configurez les paramètres de connexion selon votre environnement.

Exemple :

```
String url = "jdbc:mysql://localhost:3306/mora_trano";
String user = "root";
String password = "VOTRE_MOT_DE_PASSE";
```

Vérifiez également que le pilote MySQL Connector/J est correctement ajouté au projet.

### 5. Configurer Apache Tomcat

Dans votre environnement de développement :

1. Ajoutez Apache Tomcat 10.0.27 comme serveur.
    
2. Vérifiez la configuration du JDK.
    
3. Associez le projet au serveur Tomcat.
    
4. Vérifiez que les dépendances nécessaires sont disponibles.
    

**Important :** Tomcat 10 utilise l'espace de noms Jakarta. Les imports des Servlets doivent donc utiliser `jakarta.servlet.*` et non `javax.servlet.*`.

---

## 🚀 Lancement de l'application

Après avoir configuré le projet :

1. Démarrez MySQL.
    
2. Démarrez Apache Tomcat 10.0.27.
    
3. Déployez le projet sur Tomcat.
    
4. Ouvrez votre navigateur.
    
5. Accédez à l'application :
    

```
http://localhost:8080/mora_trano/
```

_Remplacez_ `_mora_trano_` _par le nom réel du contexte de déploiement si celui-ci est différent._

---

## 📱 Guide d'utilisation

### 1. Accéder à la page d'accueil

Depuis la page d'accueil, les visiteurs peuvent découvrir la plateforme et accéder aux fonctionnalités d'inscription et de connexion.

### 2. Créer un compte

Cliquez sur le bouton **S'inscrire**, remplissez les informations demandées et validez votre inscription.

### 3. Se connecter

Après l'inscription, accédez à la page de connexion et saisissez votre adresse e-mail et votre mot de passe.

### 4. Mot de passe oublié

En cas d'oubli du mot de passe :

1. Cliquez sur « Mot de passe oublié ? ».
    
2. Saisissez votre adresse e-mail.
    
3. Consultez votre boîte de réception.
    
4. Récupérez le code de vérification reçu.
    
5. Saisissez le code demandé.
    
6. Définissez un nouveau mot de passe.
    
7. Connectez-vous avec vos nouvelles informations.
    

### 5. Accéder à son espace personnel

Après connexion, l'utilisateur est redirigé vers l'espace correspondant à son rôle :

- Administrateur : gestion de la plateforme.
    
- Propriétaire : gestion des logements et réservations.
    
- Utilisateur : recherche et réservation de maisons.
    

---

## 👥 Gestion des utilisateurs

La plateforme distingue trois principaux rôles :

|Rôle|Description|
|---|---|
|ADMIN|Administrateur de la plateforme|
|PROPRIETAIRE|Utilisateur qui propose des maisons à louer|
|UTILISATEUR|Client qui recherche et réserve un logement|

Chaque rôle dispose d'un espace adapté à ses responsabilités et à ses fonctionnalités.

---

## 🔮 Améliorations futures

Plusieurs évolutions peuvent être envisagées pour améliorer la plateforme :

- Intégration d'un système de paiement en ligne.
    
- Notifications en temps réel.
    
- Messagerie intégrée entre clients et propriétaires.
    
- Gestion de plusieurs photos par logement.
    
- Amélioration des filtres de recherche.
    
- Optimisation de l'expérience sur mobile.
    

---

## 👨‍💻 Auteur

**Tolotraniaina Henri**

Développeur du projet **Mora Trano**.

GitHub : [@TolotraniainaHenri](https://github.com/TolotraniainaHenri)

Repository : [mora_trano](https://github.com/TolotraniainaHenri/mora_trano)

---

## 📄 Licence

Aucune licence open source n'est actuellement indiquée dans ce dépôt. Toute réutilisation ou redistribution du code doit donc respecter les droits de son auteur, sauf indication contraire.

---

<p align="center"> <strong>🏠 Mora Trano — Trouvez votre maison idéale à Madagascar.</strong> </p>
