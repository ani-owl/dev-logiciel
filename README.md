# client-serveur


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
npm install vue3-carousel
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

http://localhost:8081



### Explication :
- **Clonez le dépôt** : Cloner le projet GitLab.
- **Installation des dépendances client** : Installer les dépendances nécessaires pour le client, y compris la bibliothèque `vue3-carousel`.
- **Installation des dépendances serveur** : Installer les dépendances nécessaires au serveur via Maven.
- **Démarrage du serveur et du client** : Lancer les serveurs respectivement pour le backend (Spring Boot) et le frontend (Vue.js).
- **Tests** : Exécuter les tests pour s'assurer que tout fonctionne correctement.
- **Conclusion** : Déclaration que cette documentation est essentielle pour le bon fonctionnement de l'application.

Cela devrait permettre aux utilisateurs de suivre facilement les étapes pour installer, exécuter et tester l'application.
