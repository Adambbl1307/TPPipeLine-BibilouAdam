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

Pour valider l'intégration, comparer le numéro affiché dans Jenkins à celui reçu dans Slack et vérifier la présence du JAR. Les captures du même build permettent de relier la compilation au message reçu.

<!-- PREUVES -->

## Conclusion

Le bloc final centralise la notification de tous les résultats. Le numéro de build permet d’identifier immédiatement l’exécution concernée et le lien mène au journal utile au diagnostic.
