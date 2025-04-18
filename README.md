# client-serveur

## Contexte du Projet

Ce projet fait partie d'un cours de **Développement Logiciel** (L3 Informatique – Université de Bordeaux). L'objectif est de créer une application de **recherche d'image par similarité** avec une architecture **client-serveur** utilisant une base de données pour l'indexation des images. Voici quelques détails relatifs aux besoins et fonctionnalités du projet :

### Noyau Commun

Le projet est structuré en deux parties principales :

- **Serveur** : Le serveur est responsable de la gestion et du traitement des images, y compris leur indexation, la recherche d'images similaires, et la gestion des fichiers.
- **Client** : L'interface utilisateur permet d'interagir avec le serveur pour afficher, ajouter, supprimer et rechercher des images.

### Fonctionnalités Serveur

1. **Indexation des images** : Le serveur doit être capable d'indexer des images présentes dans un dossier spécifique et de les stocker dans une base de données.
2. **Recherche d'images similaires** : Lorsqu'une image est envoyée au serveur, ce dernier peut rechercher des images similaires dans sa base de données en fonction de différents descripteurs.
3. **Gestion des images** : Le serveur permet d'ajouter, supprimer et récupérer des images par leur identifiant unique.
4. **API REST** : Le serveur expose une API pour communiquer avec le client, en envoyant des informations sur les images disponibles, en ajoutant de nouvelles images, ou en supprimant des images existantes.

5. **Authentification** : 
  Connexion des utilisateurs via **JWT (JSON Web Token)** pour une authentification sécurisée.
  
6.  **Enregistrement des utilisateurs** : 
  Gestion des rôles des utilisateurs (utilisateur, modérateur, administrateur). Il est aussi possible pour l'utilisateur de télécharger une photo de profil lors de l'enregistrement.
  
7.  **Consultation du Profil Utilisateur** : 
  Accès aux informations personnelles de l'utilisateur via son jeton JWT.
  
8.  **Mise à jour du Profil** : 
  L'utilisateur peut modifier son nom, son email, ainsi que sa photo de profil.

9. **Déconnexion sécurisée** : 
  Suppression du jeton JWT du **SecurityContext** pour garantir la sécurité de la session.

10. **Interface Administrateur** : 
  Les administrateurs peuvent gérer les utilisateurs, supprimer des utilisateurs, mettre à jour les rôles, et ces fonctionnalités sont exclusivement accessibles aux administrateurs.


### Fonctionnalités Client

1. **Affichage des images** : Le client permet de visualiser les images disponibles sur le serveur dans un carrousel et une galerie.
2. **Recherche d'images similaires** : L'utilisateur peut sélectionner une image et voir une liste d'images similaires sur le serveur.
3. **Ajout et suppression d'images** : L'utilisateur peut ajouter de nouvelles images au serveur ou supprimer celles existantes.
4. **Téléchargement d'images** : Le client permet également à l'utilisateur de télécharger des images dans son système local.

5. **Page de Connexion** : 
  Permet à l'utilisateur de se connecter en utilisant son nom d'utilisateur et son mot de passe.  
  URL accessible : `http://localhost:8084/login`

6. **Page d'Inscription** : 
  Permet à l'utilisateur de créer un compte avec un nom d'utilisateur, un email, un mot de passe, et une photo de profil.  
  URL accessible : `http://localhost:8084/register`

7. **Page de Profil Utilisateur** : 
  Affiche les informations personnelles de l'utilisateur et permet de modifier son profil.

8.  **Dashboard Administrateur** : 
  Permet aux administrateurs de visualiser la liste des utilisateurs, leurs rôles, et de supprimer des utilisateurs(Cette fonctionnalité est en cours de développement.).  
  


### Tests

Des tests unitaires et d’intégration ont été réalisés pour valider les fonctionnalités suivantes :
- Enregistrement des utilisateurs.
- Connexion des utilisateurs.
- Gestion des profils utilisateurs.
- Gestion des utilisateurs par les administrateurs (gestion des rôles, suppression d'utilisateurs).


## Base de Données

Le projet utilise **PostgreSQL** pour le stockage des images et de leurs métadonnées. Voici les détails concernant le serveur utilisé ainsi que l'outil d'administration associé :

### Serveur et Base de Données

- **PostgreSQL (pgsql)** : La base de données PostgreSQL est utilisée pour stocker les images ainsi que leurs métadonnées (telles que l'identifiant, le nom de fichier, le type et la taille de l'image). Elle permet également d'effectuer des recherches d'images similaires à partir des descripteurs associés aux images.

### Interface d'Administration

- **phpPgAdmin** : Cette interface web est utilisée pour gérer la base de données PostgreSQL. Elle permet d'administrer les tables, d'effectuer des opérations sur la base de données et de visualiser les données directement via une interface graphique conviviale.

Vous pouvez accéder à **phpPgAdmin** via l'URL suivante :  
[phpPgAdmin - Université de Bordeaux](https://services.emi.u-bordeaux.fr/pgsql/phppgadmin/)

Cette interface vous permet de :
- Gérer les bases de données.
- Visualiser et modifier les tables et les enregistrements.
- Effectuer des requêtes SQL directement depuis l'interface.
- Ajouter ou supprimer des tables, ou bien manipuler des données à travers des interfaces graphiques.

### Activation et Réinitialisation

- Pour accéder à **phpPgAdmin**, assurez-vous que le serveur PostgreSQL est en cours d'exécution. Vous aurez besoin des identifiants pour vous connecter à l'interface.
- Si nécessaire, vous pouvez réinitialiser la base de données ou effectuer des manipulations à l'aide des outils fournis dans l'interface **phpPgAdmin**.
  
## Documentation d'Installation et de Test

### Systèmes d'Exploitation Serveur

Le serveur de l'application a été testé sur **Debian 12 (Bookworm)**. Nous nous sommes connectés à une machine distante via SSH (nom de la machine : **boursouf**) pour effectuer ces tests. 

L'application devrait fonctionner sur d'autres systèmes d'exploitation similaires (tels que Windows, Ubuntu, et MacOS), mais les tests ont été réalisés sur Debian pour assurer la compatibilité.

### Navigateurs Web Client

Le client de l'application a été testé sur les navigateurs suivants :

- **Microsoft Edge**
- **Avast Secure Browser**
- **Mozilla Firefox**

Les tests ont été réalisés sur ces navigateurs pour assurer une compatibilité optimale avec l'application. 


## Instructions d'Installation

### Clonez le dépôt du projet :
Clonez le dépôt Git avec la commande suivante :
```bash
git clone https://git@gitlab.emi.u-bordeaux.fr:pdl-l3/teams/2025/v2/v2g.git

```

### Conectez-vous à la base de données PostgreSQL :
connectez vous à la base de données PostgreSQL via l'interface **phpPgAdmin**.
https://services.emi.u-bordeaux.fr/pgsql/phppgadmin/
- Identifiant : `abedhouche`
- Mot de passe : `abedhouche`

### Installez les dépendances du client

Allez dans le dossier frontend :

```bash
cd frontend
```

Installez les dépendances du projet client avec npm :

```bash
npm install
```

nstallez également la dépendance vue3-carousel :

```bash
npm install pinia
```

## Installez les dépendances du serveur

Retournez à la racine du projet :

```bash
cd ..
```

Installez les dépendances du serveur avec Maven :

```bash
mvn clean install
```

### Démarrez le serveur
Lancez le serveur en utilisant Maven :

```bash
mvn --projects backend spring-boot:run
```

Cela lancera le client Vue.js et il sera accessible dans votre navigateur à l'adresse suivante :

http://localhost:8084



### Explication :
- **Clonez le dépôt** : Cloner le projet GitLab.
- **Installation des dépendances client** : Installer les dépendances nécessaires pour le client, y compris la bibliothèque `Pinia`.
- **Installation des dépendances serveur** : Installer les dépendances nécessaires au serveur via Maven.
- **Démarrage du serveur et du client** : Lancer les serveurs respectivement pour le backend (Spring Boot) et le frontend (Vue.js).


