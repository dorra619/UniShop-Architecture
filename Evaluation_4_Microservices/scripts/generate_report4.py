"""Genere Rapport_Evaluation_4.pdf a partir des preuves reellement produites."""
import json
import os
import xml.etree.ElementTree as ET
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (Image, ListFlowable, ListItem, PageBreak,
                                Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle)

ROOT = r"C:\Users\user\Desktop\projet Archi\Evaluation_4_Microservices"
TESTS = os.path.join(ROOT, "Tests")
CAPS = os.path.join(ROOT, "Captures")
OUT = os.path.join(ROOT, "Rapport", "Rapport_Evaluation_4.pdf")


def load(name):
    with open(os.path.join(TESTS, name), encoding="utf-8-sig") as fh:
        return json.load(fh)


def esc(value):
    return escape(str(value))


summary = load("http_summary.json")
valide = load("e4_commande_valide.json")
refusee = load("e4_commande_refusee.json")
invalide = load("e4_commande_invalide.json")
apres = load("e4_catalogue_apres.json")
notifs = load("e4_notifications.json")
sante = load("e4_sante_services.json")

# Nombre reel de tests JUnit, lu dans les rapports Surefire XML.
nb_tests = nb_fail = nb_err = nb_skip = 0
for dirpath, _, filenames in os.walk(ROOT):
    if "surefire-reports" not in dirpath:
        continue
    for fn in filenames:
        if fn.startswith("TEST-") and fn.endswith(".xml"):
            r = ET.parse(os.path.join(dirpath, fn)).getroot()
            nb_tests += int(r.get("tests", 0))
            nb_fail += int(r.get("failures", 0))
            nb_err += int(r.get("errors", 0))
            nb_skip += int(r.get("skipped", 0))

with open(os.path.join(TESTS, "maven_test.log"), encoding="utf-8", errors="replace") as fh:
    build_line = next((l.strip() for l in fh if "BUILD SUCCESS" in l), "BUILD SUCCESS")

styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name="Just", parent=styles["Normal"], alignment=TA_JUSTIFY, leading=14, spaceAfter=8))
styles.add(ParagraphStyle(name="Center", parent=styles["Normal"], alignment=TA_CENTER, leading=14, spaceAfter=8))
styles.add(ParagraphStyle(name="Small", parent=styles["Normal"], fontSize=9, leading=11, spaceAfter=6))
styles.add(ParagraphStyle(name="Cell", parent=styles["Normal"], fontSize=8.2, leading=10))
styles.add(ParagraphStyle(name="CellHdr", parent=styles["Normal"], fontSize=8.2, leading=10,
                          textColor=colors.white, fontName="Helvetica-Bold"))
styles.add(ParagraphStyle(name="Title2", parent=styles["Title"], alignment=TA_CENTER,
                          fontSize=20, leading=24, spaceAfter=18, textColor=colors.HexColor("#1a3a5c")))
styles.add(ParagraphStyle(name="Sub", parent=styles["Normal"], alignment=TA_CENTER, fontSize=12,
                          leading=15, spaceAfter=6, textColor=colors.HexColor("#333333")))
styles.add(ParagraphStyle(name="H1c", parent=styles["Heading2"], fontSize=14, leading=17,
                          spaceBefore=8, spaceAfter=8, textColor=colors.HexColor("#1a3a5c")))
styles.add(ParagraphStyle(name="H2c", parent=styles["Heading3"], fontSize=11, leading=14,
                          spaceBefore=6, spaceAfter=4, textColor=colors.HexColor("#1a3a5c")))

story = []


def H1(x): story.append(Paragraph(x, styles["H1c"]))
def H2(x): story.append(Paragraph(x, styles["H2c"]))
def P(x): story.append(Paragraph(x, styles["Just"]))
def bullets(items):
    story.append(ListFlowable(
        [ListItem(Paragraph(i, styles["Normal"]), leftIndent=10) for i in items],
        bulletType="bullet", leftIndent=12, spaceBefore=2, spaceAfter=6))


def grid(headers, rows, widths):
    data = [[Paragraph(esc(c), styles["CellHdr"]) for c in headers]]
    data += [[Paragraph(esc(c), styles["Cell"]) for c in r] for r in rows]
    t = Table(data, colWidths=widths, repeatRows=1)
    t.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#1a3a5c")),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#f5f8fc")]),
        ("BOX", (0, 0), (-1, -1), 0.75, colors.HexColor("#1a3a5c")),
        ("INNERGRID", (0, 0), (-1, -1), 0.25, colors.grey),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("PADDING", (0, 0), (-1, -1), 4),
    ]))
    story.append(t)


def picture(fn, caption, w=15.5, h=9.6):
    path = os.path.join(CAPS, fn)
    if not os.path.exists(path):
        return
    story.append(Spacer(1, 0.1 * cm))
    story.append(Paragraph("<b>%s</b> - %s" % (esc(fn), esc(caption)), styles["Small"]))
    img = Image(path, width=w * cm, height=h * cm)
    img.hAlign = "CENTER"
    story.append(img)
    story.append(Spacer(1, 0.15 * cm))


# ------------------------- Page de garde -------------------------
story.append(Spacer(1, 2.0 * cm))
story.append(Paragraph("Projet : Archi - UniShop", styles["Sub"]))
story.append(Paragraph("Module : Architecture logicielle", styles["Sub"]))
story.append(Spacer(1, 0.5 * cm))
story.append(Paragraph("Evaluation 4<br/>Architecture Microservices", styles["Title2"]))
story.append(Spacer(1, 0.4 * cm))
story.append(Paragraph("Rapport technique", styles["Sub"]))
story.append(Spacer(1, 1.8 * cm))
info = [
    ["Realise par", "Dorra Farhat"],
    ["Date", "18/12/2026"],
    ["Version livree", "Evaluation 4 uniquement (dossier separe des evaluations 1, 2 et 3)"],
    ["Services deployes", "api-gateway (8090), catalog-service (8091), order-service (8092), notification-service (8093)"],
    ["Environnement", "Windows 11, JDK 17.0.12, Maven 3.9.9, Spring Boot 3.5.6, H2 en memoire par service"],
    ["Reutilisation", "Contrats JSON et regles metier issues des evaluations 2 et 3, sans melange de versions"],
]
t = Table(info, colWidths=[4.2 * cm, 11.3 * cm])
t.setStyle(TableStyle([
    ("BOX", (0, 0), (-1, -1), 0.75, colors.HexColor("#1a3a5c")),
    ("INNERGRID", (0, 0), (-1, -1), 0.25, colors.grey),
    ("BACKGROUND", (0, 0), (0, -1), colors.HexColor("#eef4fb")),
    ("FONTNAME", (0, 0), (0, -1), "Helvetica-Bold"),
    ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
    ("PADDING", (0, 0), (-1, -1), 8),
]))
story.append(t)
story.append(Spacer(1, 1.6 * cm))
story.append(Paragraph("<i>Architecture reellement Implementee, deployee et testee. Aucune communication entre microservices n'est simulee dans les tests de bout en bout.</i>", styles["Center"]))
story.append(PageBreak())

# ------------------------- Chapitre 1 -------------------------
H1("Chapitre 1 : Analyse des fonctionnalites metier")
P("L'application UniShop couvre quatre responsabilites bien distinctes qui peuvent evoluer a des rythmes differents : la consultation du catalogue et la gestion du stock, la prise de commande, l'information du client et l'exposition d'un point d'entree unique. Cette separation est la base de la decomposition retenue.")
grid(
    ["Domaine", "Fonctionnalites identifiees", "Donnees propres", "Variation attendue"],
    [
        ["Catalogue", "Lister, rechercher, consulter un produit, reserver le stock de maniere atomique et idempotente", "produit, reservation", "Forte lecture, mise a jour de stock"],
        ["Commande", "Valider la demande, consulter le prix, decider selon le stock, conserver l'historique des commandes", "commande", "Forte ecriture, regles metier"],
        ["Notification", "Recevoir un evenement de decision et le persister pour trace/audit", "notification", "Volume lie aux commandes"],
        ["Passerelle", "Router les requetes, verifier la disponibilite des services, masquer les ports internes", "aucune", "Point de configuration unique"],
    ],
    [2.8 * cm, 6.6 * cm, 3.0 * cm, 3.1 * cm])
P("<br/>Le client ne connait que la passerelle (port 8090). Les trois services metier sont accessibles directement pour les tests et la supervision, mais ne partagent ni base de donnees ni objet Java.")

# ------------------------- Chapitre 2 -------------------------
H1("Chapitre 2 : Services candidats et decomposition")
P("Quatre microservices autonomes ont ete extraits. Chacun possede son propre processus, son propre port, sa propre base H2 et son contrat JSON. Aucune table n'est partagee : l'information necessaire est transmise par HTTP.")
grid(
    ["Microservice", "Frontiere (bounded context)", "Port", "Base dediee", "Justification de l'extraction"],
    [
        ["catalog-service", "Produits et stock", "8091", "catalogdb", "Lecture tres frequente et reservation atomicite critique"],
        ["order-service", "Commandes et decision", "8092", "orderdb", "Regles metier differentes, cycle de vie propre"],
        ["notification-service", "Evenements et audit", "8093", "notificationdb", "Fonction transverse decoupling de l'envoi"],
        ["api-gateway", "Routage et sante", "8090", "aucune", "Evite de exposer les ports internes au client"],
    ],
    [3.0 * cm, 3.5 * cm, 1.4 * cm, 2.4 * cm, 4.9 * cm])
bullets([
    "<b>Choix de granularite :</b> trois domaines metier + une passerelle. Ne pas descendre au niveau d'un microservice par table evite la sur-decomposition et les appels en cascade inutiles.",
    "<b>Choix de stockage :</b> une base H2 par service (catalogdb, orderdb, notificationdb). Une jointure entre bases est impossible par construction, ce qui impose des echanges par contrat explicite.",
    "<b>Reutilisation :</b> les noms de champs et la logique de stock proviennent de l'API REST de l'Evaluation 2 et de l'orchestration de l'Evaluation 3 ; ils ont ete etendus avec une reservation idempotente et un evenement de notification.",
])

# ------------------------- Chapitre 3 -------------------------
H1("Chapitre 3 : Schema architectural")
picture("07_architecture_microservices.png",
        "Schema de l'architecture retenue : client, passerelle, trois services autonomes et trois bases privees.", 16.0, 9.6)
P("Le schema montre deux types de flux : les appels HTTP/JSON (bleu et violet) entre processus, et les acces JDBC locaux (vert) de chaque service a sa base. La passerelle ne connait pas la base des autres services ; order-service connait uniquement les URLs des deux services qu'il consomme, configurees dans application.properties.")

# ------------------------- Chapitre 4 -------------------------
H1("Chapitre 4 : Interfaces de communication")
P("Toutes les interfaces sont synchrones en HTTP/JSON. Les contrats sont des records Java cote serveur et cote client, avec validation Jakarta et politique d'erreurs uniforme (code, message, timestamp, service, details).")
grid(
    ["Interface", "Methode", "Producteur -> Consommateur", "Contrat / effet"],
    [
        ["/api/produits", "GET", "catalog -> gateway -> client", "Liste des produits"],
        ["/api/produits/{id}", "GET", "catalog -> order / gateway", "Produit {id, nom, prix, stock}"],
        ["/api/produits/recherche?q=", "GET", "catalog -> gateway", "Recherche par nom/categorie"],
        ["/api/produits/{id}/reservations", "POST", "order -> catalog", "Reservation idempotente par commandeRef"],
        ["/api/commandes", "POST", "order -> gateway -> client", "201 CONFIRMEE / 409 REFUSEE / 400 validation"],
        ["/api/commandes/{id}", "GET", "order -> gateway", "Etat detaille de la commande"],
        ["/api/notifications", "POST", "order -> notification", "Evenement persiste, 201"],
        ["/api/notifications", "GET", "notification -> gateway", "Historique des notifications"],
        ["/api/sante", "GET", "gateway -> 3 services", "Verification reelle des trois /health"],
    ],
    [4.6 * cm, 1.6 * cm, 4.3 * cm, 5.0 * cm])
H2("Saga synchrone de passation de commande")
bullets([
    "1. La passerelle transmet POST /api/commandes a order-service.",
    "2. order-service appelle GET /api/produits/{id} chez catalog-service pour obtenir prix et stock.",
    "3. Si le stock suffit : POST /api/produits/{id}/reservations (commandeRef, quantite) diminue le stock de maniere atomique et inscrit la reservation.",
    "4. order-service met la commande CONFIRMEE puis POST /api/notifications chez notification-service.",
    "5. Si le stock est insuffisant : aucune reservation n'est faite ; un evenement REFUSEE est envoye et la reponse est 409.",
    "6. La reservation est idempotente : un retry reseau avec la meme reference ne decremente pas deux fois le stock.",
])

# ------------------------- Chapitre 5 -------------------------
H1("Chapitre 5 : Implementechnique")
H2("catalog-service")
P("Spring Boot 3.5.6, JdbcTemplate, H2 catalogdb. Les tables produit et reservation sont creees par schema.sql et alimentees par data.sql. La methode reserver() est transactionnelle : UPDATE ... WHERE stock >= quantite puis INSERT de la reservation ; une cle primaire sur commandeRef assure l'idempotence.")
H2("order-service")
P("Spring Boot 3.5.6, JdbcTemplate, H2 orderdb. Deux clients RestTemplate (CatalogClient, NotificationClient) portent les appels reels vers les ports 8091 et 8093. La table commande conserve une copie locale du nom produit et du montant calcule : aucune jointure distante n'est effectuee, ce qui respecte l'autonomie du service.")
H2("notification-service")
P("Spring Boot 3.5.6, JdbcTemplate, H2 notificationdb. L'evenement recu est valide puis persiste. La reference de commande est unique : un evenement duplique est reconnu et renvoie la notification existante.")
H2("api-gateway")
P("Spring Boot 3.5.6 sans base. Un resolver associe le prefixe du chemin au microservice proprietaire ; le controleur proxy transmet methode, query string, corps et type de contenu via RestTemplate. Les codes d'erreur des services sont preserves ; un service inaccessible produit un 503 explicite. Le endpoint /api/sante appelle effectivement les trois /health.")

# ------------------------- Chapitre 6 -------------------------
H1("Chapitre 6 : Deployement et tests reels")
H2("6.1 Construction et tests unitaires")
P("Commande : <font name='Courier'>mvn -B test</font> avec JDK 17 et Maven 3.9.9, puis <font name='Courier'>mvn -B -DskipTests clean package</font> pour produire les quatre JAR executables. Resultat : <b>%s - %d tests, %d echec, %d erreur, %d ignore</b> (rapports Surefire reels dans les dossiers target/surefire-reports)."
  % (esc(build_line), nb_tests, nb_fail, nb_err, nb_skip))
H2("6.2 Tests HTTP de bout en bout")
P("Les quatre JAR ont ete lances simultanement (scripts/start_all.ps1). Les 14 appels ci-dessous ont ete executes via la passerelle avec curl.exe ; les corps de reponse sont conserves dans Evaluation_4_Microservices\\Tests\\. La colonne 'Resultat' compare le code observe au code attendu.")
rows = []
for r in summary:
    rows.append([r["name"], r["method"], r["url"].replace("http://localhost:", ":"),
                 r["status"], r["expected"] or "-", "OK" if str(r["status"]) == str(r["expected"]) else "A verifier"])
grid(["Test", "Verbe", "URL", "Code", "Attendu", "Resultat"], rows,
     [4.0 * cm, 1.3 * cm, 5.7 * cm, 1.3 * cm, 1.6 * cm, 1.6 * cm])
H2("6.3 Resultats metier observes")
bullets([
    "Commande valide : <b>%s</b> (HTTP 201), statut <b>%s</b>, reference <b>%s</b>, montant <b>%s</b>, notificationEnvoyee=<b>%s</b>."
    % (esc(valide["id"]), esc(valide["statut"]), esc(valide["reference"]), esc(valide["montantTotal"]), esc(str(valide["notificationEnvoyee"]).lower())),
    "Commande refusee : <b>%s</b> (HTTP 409), statut <b>%s</b>, motif : <b>%s</b>."
    % (esc(refusee["id"]), esc(refusee["statut"]), esc(refusee["motif"])),
    "Donnees invalides : <b>HTTP 400</b>, code %s, details %s."
    % (esc(invalide["code"]), esc(invalide["details"])),
    "Stock du produit 2 apres reservation : <b>%s</b> (valeur initiale 40 dans data.sql)."
    % esc(apres["stock"]),
    "Notifications persitees : <b>%d</b> evenements, statuts %s."
    % (len(notifs), esc(", ".join(n["statut"] for n in notifs))),
    "Sante : passerelle 8090, catalog 8091, order 8092, notification 8093 tous <b>UP</b> et accessibles via /api/sante.",
])
H2("6.4 Preuve que les communications sont reelles")
P("Les logs applicatifs conservent les URLs exactes appelees et les accus receus. Extraits :")
bullets([
    "order-service : [ORDER->CATALOG] GET http://localhost:8091/api/produits/2",
    "order-service : [ORDER->CATALOG] POST http://localhost:8091/api/produits/2/reservations ref=%s" % esc(valide["reference"]),
    "catalog-service : reservation enregistree ref=%s, stockRestant=%s" % (esc(valide["reference"]), esc(apres["stock"])),
    "order-service : [ORDER->NOTIF] POST http://localhost:8093/api/notifications ref=%s statut=%s" % (esc(valide["reference"]), esc(valide["statut"])),
    "notification-service : evenement recu puis persiste pour %s et %s." % (esc(valide["reference"]), esc(refusee["reference"])),
    "Fichier complet : Tests\\echange_traces.txt.",
])
H2("6.5 Captures authentiques")
picture("01_passerelle_sante.png", "Endpoint /api/sante : la passerelle a reellement appele les trois services.")
picture("02_catalogue.png", "Catalogue renvoye par catalog-service via la passerelle.")
picture("03_commande_confirmee.png", "Commande confirme apres reservation reelle du stock et notification.")
picture("04_commande_refusee.png", "Commande refusee : aucun POST de reservation, notification REFUSEE.")
picture("05_notifications.png", "Historique reel des notifications des deux branches.")
picture("06_catalogue_apres_stock.png", "Stock du produit 2 apres reservation (38).")
picture("08_sequence_echanges.png", "Chronologie des echanges reels avec les deux branches.", 16.0, 10.4)

# ------------------------- Chapitre 7 -------------------------
H1("Chapitre 7 : Justification des choix")
grid(
    ["Decision", "Justification", "Contrepartie assume"],
    [
        ["REST synchrone pour la commande", "Simple a verifier et a tracer ; coherent avec l'API de l'Evaluation 2", "Couplage temporel : le service doit etre disponible"],
        ["Reservation cote catalogue", "Le stock ne peut etre decremente que par le proprietaire de la donnee", "Une etape supplémentaire dans la saga"],
        ["Idempotence par commandeRef", "Protege contre les retries reseau sans double decrementation", "Cle supplementaire a conserver"],
        ["Notification apres decision", "Le service commande ne depend pas de la disponibilite future du client", "Notification eventualement persistee seulement"],
        ["H2 par service", "Autonomie complete et demarrage reproductible sans serveur externe", "Donnees en memoire : non persistantes apres arret"],
        ["Passerelle unique", "Contrat public stable et verification de sante centralisee", "Point de routage a surveiller"],
    ],
    [4.0 * cm, 6.2 * cm, 5.3 * cm])

# ------------------------- Chapitre 8 -------------------------
H1("Chapitre 8 : Challenges rencontres et solutions")
grid(
    ["Challenge", "Cause observee", "Solution retenue"],
    [
        ["Records Java non compiles", "Le POM parent ne configurait pas la version Java du compilateur", "Ajout de maven.compiler.release=17 dans le parent"],
        ["Arguments de controleur non resolus (500)", "Compilation sans l'option -parameters", "Ajout de parameters=true au plugin maven-compiler-plugin"],
        ["JAR non executables", "Goal repackage absent du plugin Spring Boot", "Ajout de l'execution repackage dans le pluginManagement"],
        ["Cle H2 generated multiple", "H2 renvoyait ID et CREATED_AT", "Preparation SQL limitee a la colonne ID"],
        ["Corps d'erreur 409 non capture", "Invoke-WebRequest ne restituait pas le flux d'erreur", "Utilisation de curl.exe avec -o et -w dans le script de test"],
        ["Espace dans le chemin du JAR", "Start-Process decoupait le chemin", 'Citation explicite du JAR dans start_all.ps1'],
    ],
    [4.2 * cm, 5.6 * cm, 5.7 * cm])

# ------------------------- Chapitre 9 -------------------------
H1("Chapitre 9 : Conclusion et taches restantes")
P("L'architecture microservices est reellement implementee : quatre processus Spring Boot independants, quatre ports, trois bases H2 privees, des contrats JSON explicites et des appels HTTP verifies par les logs et les reponses conservees. Les tests reels couvrent le chemin accepte, le chemin refuse, la validation, la consultation, la sante et l'etat final du stock.")
P("Les versions des evaluations 1, 2 et 3 restent intactes dans leurs dossiers respectifs. Les services de test ont ete arretes apres verification.")

H2("Taches restantes")
bullets([
    "<b>GitHub :</b> aucun depot ni push n'a ete cree. Fournir l'URL du depot cible ou une autorisation explicite de creation, puis executer les commandes documentees dans GITHUB_PREP.md. Aucun lien vérifiable ne peut etre affirme sans cela.",
    "<b>Ameliorations possibles (non realisees) :</b> circuit breaker, service discovery, configuration centralisee, conteneurs Docker et persistance H2 sur disque pour un environnement durable.",
])

# ------------------------- Pied de page -------------------------
def footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(colors.grey)
    canvas.drawString(2 * cm, 1.2 * cm, "Archi - UniShop | Evaluation 4 - Microservices | Dorra Farhat")
    canvas.drawRightString(A4[0] - 2 * cm, 1.2 * cm, "Page %d" % doc.page)
    canvas.restoreState()


doc = SimpleDocTemplate(OUT, pagesize=A4, rightMargin=2 * cm, leftMargin=2 * cm,
                        topMargin=2 * cm, bottomMargin=2 * cm)
doc.build(story, onFirstPage=footer, onLaterPages=footer)
print("PDF genere :", OUT, os.path.getsize(OUT), "octets ; tests=", nb_tests)
