# TP DevOps - Intégration SonarQube (SAST)

**Bibilou Adam · EMSI Tanger · 5e année DDSI · Pr. Mohamed Kouissi · 2026/2027**

Branche : `SonarQubePipeLine-BibilouAdam`

## Objectif

Intégrer l'analyse statique de sécurité du code (SAST) à un pipeline Jenkins. Le TP reprend le projet Java Maven `TPPipeLine-BibilouAdam`. La classe `Hello` et le POM initial restent inchangés. Le code pédagogique est isolé dans [SecurityLab.java](maven/src/main/java/maven/SecurityLab.java). Il contient volontairement des constructions à examiner. Il n'expose aucun service, ne se connecte à aucune base réelle et n'est pas appelé par l'application Hello. Il ne doit pas être utilisé en production.

## Exemples à analyser

| Exemple | Risque étudié | Correction recommandée |
|---|---|---|
| Requête SQL construite par concaténation | Injection SQL si une entrée externe est transmise à la méthode | Requête paramétrée avec PreparedStatement |
| Fragment HTML construit à partir d'un nom | XSS si le fragment est rendu sans échappement | Échappement HTML adapté au contexte de rendu |
| Hachage MD5 | Algorithme inadapté pour protéger les mots de passe | Fonction spécialisée de dérivation, par exemple Argon2id |
| Génération aléatoire pour un code de sécurité | Valeur potentiellement prévisible | SecureRandom et conception adaptée au besoin |

Les exemples illustrent des risques de sécurité. La détection effective dépend de la version et du profil de qualité SonarQube. SonarQube Community Build peut signaler des Security Hotspots à examiner. L'analyse de flux avancée pour les injections nécessite une édition supérieure. Aucun nombre de vulnérabilités détectées n'est annoncé avant l'exécution.

## Architecture

GitHub → Jenkins → agent Docker `my-maven-git` → compilation Maven → SonarScanner → tableau de bord SonarQube.

Le [Jenkinsfile](Jenkinsfile) réalise le checkout, exécute `mvn -B -ntp clean package` dans maven/, lance le JAR Hello, archive l'artefact et transmet le rapport SAST. Le réseau `ci-network` permet à l'agent d'accéder au service `http://sonarqube:9000`.

Ce TP utilise la phase package. Le contrôle OWASP exécuté pendant verify dans le POM initial n'est pas lancé. Le Quality Gate est consulté séparément dans SonarQube afin de pouvoir examiner un rapport contenant des faiblesses intentionnelles, même si le Gate échoue.

## Configuration

1. Démarrer Docker Desktop sous Windows. Depuis PowerShell :

   ```powershell
   Set-Location "$HOME\TP-Docker-Compose"
   docker compose up -d
   docker compose ps
   ```

2. Ouvrir SonarQube à http://localhost:9000 et créer un projet local nommé `SonarQubePipeLine-BibilouAdam` avec la même clé. Définir main comme branche principale du projet SonarQube. Le projet SonarQube dédié analyse la branche Git de ce TP comme sa branche principale.
3. Créer un Project Analysis Token pour ce nouveau projet. Dans Jenkins, créer un identifiant **Secret text** nommé `sonar-sast-token`. Ne jamais publier le jeton.
4. Créer un nouveau job Pipeline dans Jenkins http://localhost:8080, avec ces paramètres :

   | Paramètre | Valeur |
   |---|---|
   | Nom | SonarQubePipeLine-BibilouAdam |
   | Définition | Pipeline script from SCM |
   | SCM | Git |
   | Dépôt | https://github.com/Adambbl1307/TPPipeLine-BibilouAdam.git |
   | Branche | `*/SonarQubePipeLine-BibilouAdam` |
   | Script Path | Jenkinsfile |

5. Lancer un build. Vérifier le JAR, le journal Maven et SonarScanner. Ouvrir http://localhost:9000/dashboard?id=SonarQubePipeLine-BibilouAdam puis examiner Issues, Security Hotspots et Quality Gate.

## Vérification avant exécution CI

Les deux classes Java ont été compilées avec OpenJDK 21 (options source et cible 8). La classe Hello a également été exécutée et affiche son message habituel. La compilation Maven complète et l'analyse SonarQube restent à confirmer dans l'environnement Jenkins.

## Résultats et captures

<!-- CAPTURES_ET_RESULTATS -->

L'exécution CI, les problèmes signalés et le résultat du Quality Gate seront documentés avec les captures réelles du TP.

## Références

- [SonarQube Community Build - Java](https://docs.sonarsource.com/sonarqube-community-build/analyzing-source-code/languages/java)
- [Différences entre éditions](https://docs.sonarsource.com/sonarqube-community-build/feature-comparison-table)
- [Comprendre les Security Hotspots](https://docs.sonarsource.com/sonarqube-community-build/user-guide/security-hotspots)
