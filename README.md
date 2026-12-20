# TP DevOps — Intégration de Slack à Jenkins

**Bibilou Adam · EMSI Tanger · 5ᵉ année DDSI · Pr. Mohamed Kouissi · 2026/2027**

Branche dédiée `SlackPipeLine-BibilouAdam` · [Jenkinsfile](Jenkinsfile) · [Projet Maven](maven/pom.xml)

## Objectif et réalisation

L’objectif est de connaître le résultat d’une compilation depuis Slack et de retrouver le journal correspondant en un clic. Le job Jenkins utilise un agent Docker créé à partir de l’image locale `my-maven-git`.

| Étape | Opération | Contrôle |
| --- | --- | --- |
| Clone | Jenkins récupère la branche configurée dans le job. | La console indique la révision Git. |
| Build Maven | Dans `maven/`, Jenkins lance `mvn -B -ntp clean package`, puis exécute le JAR. | Une erreur de compilation ou d’exécution interrompt les étapes suivantes. |
| Archivage | Jenkins conserve le JAR et son empreinte. | Le fichier est téléchargeable depuis le build. |
| Notification | Le bloc `post/always` appelle `slackSend` même en cas d’échec du build. | Le message indique le statut, le job, le numéro et le lien du build. |

Le vert indique un succès, le rouge un échec et l’orange un autre état. Si Slack refuse l’envoi, `failOnError` fait échouer le job. Le statut envoyé décrit les étapes précédant la notification. Jenkins lit le jeton depuis ses identifiants sécurisés. Le dépôt ne contient que son identifiant.

Cette branche cible la compilation et la notification. La phase Maven `package` précède `verify`, où le projet exécute OWASP Dependency-Check. Le pipeline SonarQube reste sur `main`.

## Vérification

La classe `maven.Hello` a été compilée et exécutée séparément avec OpenJDK 21 et les options source et cible 8. La sortie observée est `Hello DevOps, Today is Tuesday, 17 Avril 2026, V1`. La date fait partie du texte du programme.

## Configuration du job

1. Installer [Slack Notification](https://plugins.jenkins.io/slack/) et Docker Pipeline sur Jenkins. Vérifier que Docker dispose de l’image `my-maven-git`.
2. Installer le bot Slack dans l’espace de travail avec le droit `chat:write` et l’inviter dans le canal du TP. Enregistrer son jeton dans Jenkins comme **Secret text** avec l’identifiant `slack-token`.
3. Dans **Manage Jenkins → System → Slack**, renseigner l’espace de travail, sélectionner ce jeton, activer **Custom slack app bot user** et définir le canal. Tester la connexion.
4. Créer un job **Pipeline script from SCM** avec Git, le dépôt `https://github.com/Adambbl1307/TPPipeLine-BibilouAdam.git`, la branche `*/SlackPipeLine-BibilouAdam` et le chemin `Jenkinsfile`. Le paramètre `SLACK_CHANNEL` vaut `#jenkins-ci` par défaut.
5. Lancer le build puis consulter **Console Output**. Un lien Jenkins en `localhost` fonctionne sur la machine qui héberge Jenkins.

## Exécution Jenkins et Slack

Le 20 décembre 2026 à 23 h 18, le build n°1 de la branche dédiée a réussi dans Jenkins 2.528.2. Le JAR a été archivé et Slack a reçu le message `SUCCESS | SlackPipeLine-BibilouAdam #1 | Voir le build` dans `#jenkins-ci`.

| Indicateur | Résultat observé |
|---|---|
| Statut Jenkins | Finished: SUCCESS |
| Durée du build | 37 s |
| Artefact | maven-1.1.1-SNAPSHOT.jar (2,47 KiB) |
| Notification Slack | Reçue, build n°1 |
| Identifiant du credential | slack-token |

Lors de l’installation du plugin, Jenkins a signalé une erreur DNS temporaire. La résolution de `updates.jenkins.io` a ensuite été vérifiée depuis PowerShell et depuis le conteneur. Le test de connexion Slack a réussi.

### Captures de réalisation

**1. Configuration Slack et test de connexion réussi**

![Configuration Slack dans Jenkins](01-configuration-slack.webp)

**2. Démarrage du pipeline et de l’agent Docker**

![Début du journal Jenkins](02-console-debut.webp)

**3. Fin du journal et réussite de l’envoi**

![Fin du journal Jenkins](03-console-succes.webp)

**4. Résumé du build et JAR archivé**

![Résultat du build n°1](04-build-reussi.webp)

**5. Notification reçue dans Slack**

![Notification de succès dans Slack](05-notification-slack.webp)

Le scénario réussi est validé. Le scénario d’échec est prévu dans le Jenkinsfile, mais n’a pas été testé lors de cette exécution.

## Conclusion

Le bloc final centralise la notification de tous les résultats. Le numéro de build permet d’identifier immédiatement l’exécution concernée et le lien mène au journal utile au diagnostic.

