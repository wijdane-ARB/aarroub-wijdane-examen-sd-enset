# Question 9 — Proposition de securite du systeme distribue

## Implementation POC
- Spring Security WebFlux a la passerelle : authentification HTTP Basic stateless, mots de passe BCrypt en memoire, secrets injectes par variables d'environnement (fichier .env local non versionne).
- Deux roles : ADMIN (lecture, creation et changement d'etat), READER (lecture et assistant MCP en consultation). Les controles sont appliques cote serveur; un lecteur peut voir les formulaires mais les modifications sont refusees (403). Requete anonyme : 401.
- React : formulaire de connexion, verification /api/auth/me, identifiants conserves uniquement en memoire, deconnexion. Nginx transmet /api vers la passerelle; pas de stockage persistant des identifiants cote navigateur. Le header Authorization est retire avant le routage vers les services metier.
- Docker : seuls le frontend et la passerelle sont publies sur localhost. Les services metier, Eureka, Config et Axon restent accessibles sur le reseau Docker interne. Les bases et evenements existants sont conserves.

## Architecture de securite cible (proposition, non implementee)
- Fournisseur d'identite Keycloak/OIDC, Authorization Code + PKCE pour React, jetons JWT courts valides a la passerelle et dans chaque service (signature, issuer, audience, expiration). MFA, rotation et revocation des sessions.
- Autorisation par roles et par proprietaire des comptes/beneficiaires/virements; filtrage des donnees MCP selon le client authentifie. Le POC partage un jeu de donnees de demonstration et ne fournit pas cette isolation multi-client.
- HTTPS/TLS pour navigateur et passerelle, mTLS ou identites de service avec OAuth2 client credentials entre services, securisation Axon gRPC/TLS et des endpoints MCP. Cloisonnement reseau, secrets dans un coffre, rotation des certificats, chiffrement des bases et sauvegardes, journaux d'audit sans secrets ni RIB complets.
- Limitation de debit, protection contre brute force, validation des entrees, controles anti-CSRF adaptes au mode de session, politique CORS restrictive, surveillance et alertes.

## Limites et tests
Le POC local HTTP Basic ne chiffre pas les communications : ne pas exposer sur Internet ni utiliser de vraies donnees bancaires. TLS/mTLS, authentification interservices, Keycloak et isolation par client sont proposes, pas deployes. L'absence de publication des ports n'authentifie pas les services entre eux. Les tests suivants doivent etre effectues apres installation : acces anonyme 401; admin authentifie 200; lecteur authentifie 200 en GET et 403 en POST; connexion React puis consultation MCP. Ne pas publier les mots de passe ni .env.
