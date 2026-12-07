# Captures originales de tests

- [01-structure-maven.png](01-structure-maven.png) — Structure du projet Maven
- [02-axon-dashboard.png](02-axon-dashboard.png) — Interface Axon Server
- [03-beneficiaire-health.png](03-beneficiaire-health.png) — Santé du service bénéficiaires
- [04-beneficiaire-creation.png](04-beneficiaire-creation.png) — Création du bénéficiaire par API
- [05-beneficiaire-h2.png](05-beneficiaire-h2.png) — Projection du bénéficiaire dans H2
- [06-rib-invalide.png](06-rib-invalide.png) — Rejet du RIB invalide : HTTP 400
- [07-virement-creation.png](07-virement-creation.png) — Création du virement PENDING
- [08-virement-liste.png](08-virement-liste.png) — Consultation des virements
- [09-virement-montant-invalide.png](09-virement-montant-invalide.png) — Rejet des montants invalides
- [10-virement-execution.png](10-virement-execution.png) — Mise à jour de l’état : EXECUTED
- [11-transition-interdite.png](11-transition-interdite.png) — Rejet d’une transition interdite
- [12-virement-h2.png](12-virement-h2.png) — Projection des virements dans H2
- [13-mcp-outils.png](13-mcp-outils.png) — Outils MCP découverts par le chatbot
- [14-mcp-beneficiaires.png](14-mcp-beneficiaires.png) — Réponse du chatbot sur les bénéficiaires
- [15-mcp-total.png](15-mcp-total.png) — Total exécuté : 1 500 DH
- [16-mcp-dates.png](16-mcp-dates.png) — Consultation des dates exactes
- [17-mcp-lecture-seule.png](17-mcp-lecture-seule.png) — Refus de réaliser un virement par le chatbot
- [18-sante-services-local.png](18-sante-services-local.png) — Six services locaux UP
- [19-eureka.png](19-eureka.png) — Services enregistrés dans Eureka
- [20-gateway-api.png](20-gateway-api.png) — Appels des API via la passerelle
- [21-react-dashboard.png](21-react-dashboard.png) — Premier tableau de bord React
- [22-react-beneficiaires.png](22-react-beneficiaires.png) — Création du second bénéficiaire dans React
- [23-react-virement-pending.png](23-react-virement-pending.png) — Création d’un virement de 750 DH
- [24-react-virement-execute.png](24-react-virement-execute.png) — Exécution du virement dans React
- [25-react-dashboard-final.png](25-react-dashboard-final.png) — Tableau de bord : 2 250 DH exécutés
- [26-react-chatbot-final.png](26-react-chatbot-final.png) — Assistant : total actualisé à 2 250 DH
- [27-react-build.png](27-react-build.png) — Compilation de production Vite
- [28-maven-build.png](28-maven-build.png) — Compilation et empaquetage Maven des six modules
- [29-docker-images.png](29-docker-images.png) — Sept images applicatives construites
- [30-compose-up.png](30-compose-up.png) — Démarrage des huit conteneurs
- [31-compose-ps.png](31-compose-ps.png) — État des huit conteneurs
- [32-docker-health.png](32-docker-health.png) — Six services Docker UP avant sécurisation
- [33-docker-frontend.png](33-docker-frontend.png) — Tableau de bord Docker, base initialement vide
- [34-docker-chatbot.png](34-docker-chatbot.png) — Réponse Ollama/MCP en environnement Docker
- [35-github-actions.png](35-github-actions.png) — Exécution du workflow GitHub Actions
- [36-securite-deploiement.png](36-securite-deploiement.png) — Reconstruction Gateway/React et démarrage des conteneurs après ajout de la sécurité

Les captures 01 à 35 précèdent la mise en place de la sécurité. La capture 36 confirme le redémarrage après sécurisation, pas les tests d’authentification.
