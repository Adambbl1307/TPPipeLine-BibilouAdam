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

Les exemples illustrent des risques de sécurité. La détection effective dépend de la version et du profil de qualité SonarQube. SonarQube Community Build peut signaler des constructions à examiner. L'analyse de flux avancée pour les injections nécessite une édition supérieure. Les résultats observés sont documentés ci-dessous.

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

## Résultats de l'exécution

Le 21 décembre 2026, le build Jenkins n°1 (Jenkins 2.528.2) a réussi sur la branche dédiée. Les deux classes Java sont compilées par Maven, l'application Hello est exécutée et le JAR est archivé. Le rapport SAST a été transmis à SonarQube Community Build 26.12.0.136340. Le journal indique `ANALYSIS SUCCESSFUL`, `BUILD SUCCESS` et `Finished: SUCCESS`.

- Révision analysée : `309f30779b864a6e71d5830ed1a1933998d204ce`.
- Durée de l'analyse : 7,640 s.
- Durée totale de l'étape Maven SonarScanner : 19,501 s.
- Clé SonarQube : `SonarQubePipeLine-BibilouAdam` (nom affiché : maven).
- Quality Gate : **Passed**.

| Indicateur (Overall Code) | Résultat |
|---|---|
| Lignes de code | 35 |
| Issues distinctes | 4 |
| Security | 3 issues, note D |
| Reliability | 1 issue, note D |
| Maintainability | 1 issue, note A |
| Coverage | 0,0 % |
| Duplications | 0,0 % |
| Security Hotspots / Accepted issues | 0 / 0 |
| Effort estimé | 1 h 05 min |

Une issue peut impacter plusieurs qualités logicielles. La requête SQL dynamique apparaît dans Security et Maintainability, d'où quatre issues distinctes plutôt que cinq. Le Quality Gate a réussi selon sa configuration, sans garantir l'absence de faiblesses.

## Analyse des issues et remédiation

Les quatre issues ouvertes se trouvent dans SecurityLab.java.

| Problème | Impact et sévérité | Correction recommandée |
|---|---|---|
| MD5, ligne 34 | Security / High | Fonction spécialisée de dérivation de mot de passe, comme Argon2id |
| Création répétée de Random, ligne 39 | Reliability / High | Réutiliser une instance adaptée |
| Construction dynamique d'une requête SQL, ligne 21 | Security / Medium ; Maintainability / Low | PreparedStatement et paramètres |
| Pseudo-aléatoire non cryptographique, ligne 39 | Security / Medium | SecureRandom pour une valeur de sécurité |

La version Community signale une construction SQL à examiner, mais ne réalise pas l'analyse de flux avancée des injections critiques SQL/XSS. Le fragment HTML non échappé constitue un exemple de risque XSS qui n'a pas été signalé lors de cette analyse. Le succès du pipeline signifie que le rapport a été transmis et le Quality Gate passé, pas que le code est exempt de problèmes.

## Captures d'exécution

### Démarrage du build Jenkins

![Clonage Git et lancement de l'agent Docker](sonar-01-jenkins-clone.webp)

### Jenkins et SonarScanner : succès

![Analyse et build terminés avec succès](sonar-02-jenkins-succes.webp)

### SonarQube : Quality Gate et métriques

![Résultats de l'analyse du code global](sonar-03-quality-gate.webp)

### SonarQube : issues détectées

![Les quatre issues dans SecurityLab.java](sonar-04-issues.webp)

## Conclusion

Le TP valide l'intégration GitHub, Jenkins, Maven et SonarQube via Docker. Les faiblesses pédagogiques restent isolées et intentionnelles, afin de conserver un exemple d'analyse statique reproductible. Les corrections recommandées sont documentées sans prétendre qu'elles ont été implémentées ou testées. Aucun token n'est publié.

## Références

- [SonarQube Community Build - Java](https://docs.sonarsource.com/sonarqube-community-build/analyzing-source-code/languages/java)
- [Différences entre éditions](https://docs.sonarsource.com/sonarqube-community-build/feature-comparison-table)
- [Comprendre les Security Hotspots](https://docs.sonarsource.com/sonarqube-community-build/user-guide/security-hotspots)
