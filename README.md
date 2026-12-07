# ENSET Bank — Systèmes distribués agentiques

**Wijdane AARROUB | ENSET | 7 décembre 2026**

POC bancaire : gestion des bénéficiaires et des virements, CQRS / Event Sourcing avec Axon, assistant conversationnel Spring AI / Ollama / MCP, React et architecture distribuée Spring Cloud.

## Architecture

- `beneficiary-service` : commandes, événements, projection H2 et outils MCP de consultation (8081 interne).
- `transfer-service` : création et changement d’état, projection H2 et outils MCP (8082 interne).
- `chat-bot-service` : assistant de consultation avec Qwen 2.5 7B et MCP (8083 interne).
- `discovery-service` : Eureka (8761 interne).
- `config-service` : configuration centralisée depuis `config-repo/` (9999 interne).
- `gateway-service` : routage réactif et sécurité (8888 localhost).
- `frontend` : React / Vite, distribué par Nginx (5173 localhost).
- Axon Server : bus et magasin d’événements (8024/8124 internes).

![Architecture](docs/architecture-technique.png)

## Prérequis

Docker Desktop avec Compose v2, Java 21 et Maven 3.9+ (ou image Maven Docker), Node.js 24 pour le développement local, Ollama installé sur l’hôte Windows. Le modèle utilisé est `qwen2.5:7b`. Le port 11434 d’Ollama doit être accessible depuis le réseau Docker (`host.docker.internal`). Ne pas exposer Ollama sur Internet.

## Démarrage (PowerShell, depuis la racine du projet)

1. Vérifier Docker et Ollama : `docker version`, `ollama list`. Si le modèle manque : `ollama pull qwen2.5:7b`.
2. Créer un fichier `.env` local ignoré par Git contenant deux mots de passe aléatoires distincts d’au moins 12 caractères. Exemple PowerShell, **uniquement si `.env` n’existe pas** :

```powershell
if (-not (Test-Path .env)) {
  $admin = [guid]::NewGuid().ToString('N')
  $reader = [guid]::NewGuid().ToString('N')
  @("BANK_ADMIN_PASSWORD=$admin", "BANK_READER_PASSWORD=$reader") | Set-Content .env -Encoding ASCII
}
```

3. Construire les JAR (les Dockerfiles Java copient les JAR déjà compilés) :

```powershell
mvn -B clean package -DskipTests
```

Si Maven n’est pas disponible sous Windows, utiliser Docker :

```powershell
docker run --rm -v "${PWD}:/workspace" -w /workspace maven:3.9-eclipse-temurin-21-alpine mvn -B clean package -DskipTests
```

4. Créer les répertoires persistants et lancer l’application :

```powershell
New-Item -ItemType Directory -Force -Path docker-data/axon/data,docker-data/axon/events,docker-data/axon/config,docker-data/beneficiaries,docker-data/transfers | Out-Null
docker compose config --quiet
docker compose build
docker compose up -d --no-build
docker compose ps
```

5. Ouvrir http://localhost:5173. Se connecter avec `admin` ou `reader` et le mot de passe correspondant dans `.env`. Les données Docker sont distinctes des données de développement. Les ports internes ne sont plus publiés après la sécurisation.

Si les dépendances MCP ne sont pas encore prêtes : `docker compose logs --tail=80 chat-bot-service`. Le redémarrage sur échec permet une nouvelle tentative après disponibilité des serveurs. Vérifier aussi Ollama. Ne pas supprimer `docker-data/`.

## API et règles métier

Toutes les requêtes métier passent par le Gateway (`http://localhost:8888`). Authentification Basic dans le POC local.

| Méthode | Route | Rôle |
|---|---|---|
| GET | `/api/auth/me` | Authentifié |
| GET | `/api/beneficiaries`, `/api/beneficiaries/{id}` | ADMIN / READER |
| POST | `/api/beneficiaries` | ADMIN |
| GET | `/api/transfers`, `/api/transfers/{id}` | ADMIN / READER |
| POST | `/api/transfers` | ADMIN |
| PUT | `/api/transfers/{id}/status` | ADMIN |
| GET | `/api/chat/tools` | ADMIN / READER |
| POST | `/api/chat` | ADMIN / READER |
| GET | `/actuator/health` | Public (Gateway) |

RIB : 24 chiffres. Montant strictement supérieur à 100 DH et couvert par le solde simulé de 10 000 DH. Transition autorisée : PENDING vers EXECUTED, REJECTED ou CANCELED ; états terminaux. Le chatbot ne dispose que d’outils MCP de lecture. Le POC ne réalise pas de débit bancaire réel.

## Tests et sécurité

```powershell
curl.exe -i http://localhost:8888/api/beneficiaries
# attendu : 401 sans authentification
curl.exe -i -u admin http://localhost:8888/api/beneficiaries
# saisir le mot de passe à l’invite ; attendu : 200
curl.exe -i -u reader -X POST -H "Content-Type: application/json" -d "{}" http://localhost:8888/api/beneficiaries
# attendu : 403
```

L’authentification Basic, BCrypt, les rôles et l’isolation réseau sont implémentés dans le code Q9. Les images sécurisées ont été reconstruites et les conteneurs démarrés ; les tests de login/401/403 restent à confirmer. Pour une vraie banque, prévoir OIDC/Keycloak, JWT, TLS/mTLS, autorisation par propriétaire, secrets gérés, audit et isolation client. HTTP Basic sans TLS est réservé à cette démonstration locale. Ne jamais publier `.env` ni des données bancaires réelles.

## DevOps

`.github/workflows/ci.yml` compile les modules Java, construit React, valide Compose, construit les images et archive les artefacts. Le workflow a été lancé sur GitHub Actions. Les tests Maven sont actuellement désactivés (`-DskipTests`) et le déploiement distant automatisé n’est pas configuré. Les tests fonctionnels ont été exécutés manuellement.

## Documentation et remise

- [Rapport PDF](docs/Rapport-Wijdane-AARROUB.pdf)
- [Architecture](docs/architecture-technique.png) et [diagramme de classes](docs/diagramme-classes.png)
- [Proposition de sécurité](docs/SECURITE.md)
- [Captures de tests](screenshots/INDEX.md)

Dépôt : https://github.com/wijdane-ARB/wijdane_AARROUB . Le sujet exige un dépôt `nom-prenom-examen-sd-enset` rendu public à la fin et une remise sur Classroom. Vérifier ces consignes et le Google Sheet avant la remise. Ne pas versionner `.env`, les bases H2, les données Axon, `target/` ni `node_modules/`.
