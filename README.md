![FlowStage — Gestion et suivi des stages à l’IIT](.github/images/flowstage.svg)

<p align="center">
  <a href="#démo-locale"><strong>Lancer la démo</strong></a>　·　<a href="#parcours-de-suivi">Parcours de suivi</a>　·　<a href="#architecture">Architecture</a>　·　<a href="#tests">Tests</a>　·　<a href="#équipe">Équipe</a>
</p>

**FlowStage réunit étudiants, enseignants et administration autour du même dossier de stage.** Le tableau de bord permet de repérer les échéances proches et les stages sans encadrant.

![Tableau de bord avec les échéances et la progression de chaque stage](.github/images/dashboard.png)

## Parcours de suivi

Essayez les trois rôles avec les données de démonstration. Le bouton **Changer de rôle** permet de passer d’un compte à l’autre.

| Rôle | Action à essayer | Résultat attendu |
| --- | --- | --- |
| Administration | Filtrer les stages **Sans encadrant** et affecter un enseignant. | Le dossier apparaît dans les encadrements de cet enseignant. |
| Étudiant | Ouvrir le dossier de Yassine Gharbi, déclarer 70 % et joindre un lien vers le rapport. | Le bilan rejoint l’historique et le livrable devient visible pour l’encadrant. |
| Enseignant | Ouvrir ce même dossier avec `ens1`, consulter le dépôt et valider la troisième étape sur quatre. | La progression validée passe à 75 %. Le bilan étudiant reste à 70 %. |

> **70 % déclarés, 75 % validés**
>
> L’étudiant estime le travail accompli. L’enseignant valide les étapes sur la base des livrables. La fiche conserve les deux mesures et l’historique des déclarations.

![Fiche de suivi avec un bilan étudiant à 70 %, trois étapes validées sur quatre et les bilans précédents](.github/images/suivi.png)

## Démo locale

**Prérequis** — Git, Docker et Docker Compose v2. Docker compile l’application et démarre MySQL. Aucun JDK ni environnement Node.js local n’est nécessaire pour cette démo.

```sh
git clone https://github.com/Youssef-ben-Abdallah/FlowStage.git
cd FlowStage
```

**1. Créer le fichier `.env`** à la racine du dépôt à partir de [`.env.example`](.env.example). Les commandes suivantes génèrent trois secrets distincts pour une première installation. Si le fichier existe déjà, conserver les identifiants associés au volume MySQL.

<details>
<summary>Windows · PowerShell 7</summary>

```powershell
if (!(Test-Path .env)) {
    function New-FlowStageSecret {
        [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(48))
    }
    @(
        "MYSQL_ROOT_PASSWORD=$(New-FlowStageSecret)"
        "MYSQL_PASSWORD=$(New-FlowStageSecret)"
        "JWT_SECRET=$(New-FlowStageSecret)"
        "APP_SEED_ENABLED=false"
    ) | Set-Content -Encoding ascii .env
}
```

</details>

<details>
<summary>Linux et macOS · Bash avec OpenSSL</summary>

```bash
if [ ! -e .env ]; then
  (
    set -e
    umask 077
    root_password=$(openssl rand -hex 24)
    db_password=$(openssl rand -hex 24)
    jwt_secret=$(openssl rand -base64 48)
    printf 'MYSQL_ROOT_PASSWORD=%s\nMYSQL_PASSWORD=%s\nJWT_SECRET=%s\nAPP_SEED_ENABLED=false\n' \
      "$root_password" "$db_password" "$jwt_secret" > .env
  )
fi
```

</details>

**2. Démarrer la démo** avec sa base de données dédiée.

```sh
docker compose -f docker-compose.yml -f compose.demo.yml up -d --build --wait
```

**3. Ouvrir [la page de connexion](http://localhost:8080/login)** et choisir un rôle. Le bouton **Changer de rôle** ferme la session en cours et ramène aux trois raccourcis.

<details>
<summary>Voir la page de connexion et les accès de démonstration</summary>

![Connexion à IIT Stages avec les raccourcis Administration, Enseignant et Étudiant](.github/images/connexion.png)

| Rôle | Identifiant | Mot de passe |
| --- | --- | --- |
| Administration | `admin` | `admin123` |
| Enseignant | `ens1` | `ens123` |
| Étudiant | `etu1` | `etu123` |

</details>

Ces comptes sont réservés à une démonstration locale sur données fictives. Le fichier [compose.demo.yml](compose.demo.yml) active les raccourcis et utilise le volume `mysql_demo_data`. La configuration standard utilise `mysql_stages_data`.

Pour arrêter la démo sans supprimer ses données, exécuter `docker compose -f docker-compose.yml -f compose.demo.yml stop`.

## Architecture

![Deux modes de rendu dans une session web, avec des services communs et MySQL](.github/images/architecture.svg)

Le portail utilise **une seule session web**. Spring MVC et Thymeleaf rendent les pages et les formulaires côté serveur (SSR). JavaScript charge les données du tableau de bord et envoie les formulaires de suivi en JSON (CSR).

| Couche | Rôle dans l’application |
| --- | --- |
| [Spring MVC](src/main/java/spring/jpa/controller/mvc) et [Thymeleaf](src/main/resources/templates) | Navigation par rôle, formulaires et fiches de stage. |
| [JavaScript](src/main/resources/static/js) et [REST](src/main/java/spring/jpa/controller/rest) | Filtres, graphiques, export CSV et dialogues de suivi. |
| [Spring Security](src/main/java/spring/jpa/security) | Session et protection CSRF sous `/espace`, jetons JWT sous `/api` pour les clients externes. |
| [Services](src/main/java/spring/jpa/service) et [Spring Data JPA](src/main/java/spring/jpa/repository) | Règles métier, transactions et persistance dans MySQL 8. |

Les styles compilés sont inclus. Pour modifier le tableau de bord, éditer [ui.css](ui.css), puis exécuter `npm ci` et `npm run build` avec Node.js.

## Tests

Avec un **JDK 17** et le Maven Wrapper fourni, lancer la suite depuis la racine du dépôt. Les tests utilisent H2 en mémoire.

```powershell
# Windows
.\mvnw.cmd test
```

```sh
# Linux et macOS
./mvnw test
```

La [suite de 29 tests](src/test/java/spring/jpa) couvre les parcours MVC (14), l’API REST (7), les règles métier (5), la persistance (2) et les jetons JWT (1). [GitHub Actions](https://github.com/Youssef-ben-Abdallah/FlowStage/actions/workflows/verification.yml) exécute `mvn verify` sur chaque demande de fusion vers `main` et sur les modifications des sources ou de la configuration Maven.

## Équipe

[Youssef](https://github.com/Youssef-ben-Abdallah) · [Mariem](https://github.com/Mariembenslim) · [Malek](https://github.com/MalekBelhassen)
