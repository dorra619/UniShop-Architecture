"""Genere les deux schematiques livres avec l'Evaluation 4 (images reelles, non simulees)."""
import math
import os
from PIL import Image, ImageDraw, ImageFont

OUT = r"C:\Users\user\Desktop\projet Archi\Evaluation_4_Microservices\Captures"
os.makedirs(OUT, exist_ok=True)


def f(size, bold=False):
    name = "arialbd.ttf" if bold else "arial.ttf"
    for root in ("C:/Windows/Fonts", "/usr/share/fonts/truetype/dejavu"):
        p = os.path.join(root, name if root.startswith("C:") else "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf")
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def center_text(d, box, text, font, fill=(20, 35, 55)):
    x0, y0, x1, y1 = box
    bb = d.textbbox((0, 0), text, font=font)
    w, h = bb[2] - bb[0], bb[3] - bb[1]
    d.text(((x0 + x1 - w) / 2, (y0 + y1 - h) / 2 - 2), text, font=font, fill=fill)


def box(d, xy, title, subtitle, fill):
    d.rounded_rectangle(xy, radius=12, fill=fill, outline=(35, 70, 110), width=3)
    x0, y0, x1, y1 = xy
    center_text(d, (x0, y0 + 10, x1, y0 + 45), title, f(20, True), (10, 30, 55))
    if subtitle:
        center_text(d, (x0, y0 + 48, x1, y1 - 8), subtitle, f(14), (45, 65, 85))


def arrow(d, start, end, color=(25, 85, 150), label=None, dashed=False, width=3):
    sx, sy = start
    ex, ey = end
    angle = math.atan2(ey - sy, ex - sx)
    if dashed:
        step, gap = 12, 8
        dist = math.hypot(ex - sx, ey - sy)
        pos = 0.0
        while pos < dist:
            nx = sx + math.cos(angle) * pos
            ny = sy + math.sin(angle) * pos
            nx2 = sx + math.cos(angle) * min(pos + step, dist)
            ny2 = sy + math.sin(angle) * min(pos + step, dist)
            d.line([(nx, ny), (nx2, ny2)], fill=color, width=width)
            pos += step + gap
    else:
        d.line([start, end], fill=color, width=width)

    ah = 13
    p1 = (ex - ah * math.cos(angle - 0.45), ey - ah * math.sin(angle - 0.45))
    p2 = (ex - ah * math.cos(angle + 0.45), ey - ah * math.sin(angle + 0.45))
    d.polygon([end, p1, p2], fill=color)

    if label:
        mx, my = (sx + ex) / 2, (sy + ey) / 2
        font = f(13, True)
        bb = d.textbbox((0, 0), label, font=font)
        w, h = bb[2] - bb[0], bb[3] - bb[1]
        d.rectangle((mx - w / 2 - 5, my - h / 2 - 3, mx + w / 2 + 5, my + h / 2 + 3), fill="white")
        d.text((mx - w / 2, my - h / 2 - 2), label, font=font, fill=color)


# ---------- Schema d'architecture ----------
im = Image.new("RGB", (1500, 900), "white")
d = ImageDraw.Draw(im)
d.text((40, 22), "Architecture microservices UniShop - Evaluation 4", font=f(28, True), fill=(20, 45, 75))

box(d, (50, 100, 280, 210), "Client", "Navigateur / application", (222, 236, 250))
box(d, (360, 100, 660, 230), "api-gateway", "port 8090 - point d'entree", (210, 230, 250))
box(d, (780, 100, 1080, 230), "order-service", "port 8092 - domaine commande", (255, 235, 210))
box(d, (360, 420, 660, 550), "catalog-service", "port 8091 - catalogue & stock", (220, 245, 225))
box(d, (1080, 420, 1380, 550), "notification-service", "port 8093 - notifications", (240, 225, 250))
box(d, (360, 700, 660, 790), "H2 catalogdb", "base privee", (240, 248, 240))
box(d, (780, 700, 1080, 790), "H2 orderdb", "base privee", (255, 248, 235))
box(d, (1080, 700, 1380, 790), "H2 notificationdb", "base privee", (248, 240, 255))

arrow(d, (280, 155), (360, 165), label="HTTP/JSON")
arrow(d, (660, 165), (780, 165), label="POST /api/commandes")
arrow(d, (500, 230), (500, 420), label="GET /api/produits")
arrow(d, (650, 215), (1080, 480), label="GET /api/notifications", color=(90, 110, 160))
arrow(d, (820, 230), (600, 420), label="GET + POST reservation")
arrow(d, (1040, 230), (1230, 420), label="POST /api/notifications")
arrow(d, (510, 550), (510, 700), color=(70, 130, 80), label="JDBC")
arrow(d, (930, 230), (930, 700), color=(70, 130, 80), label="JDBC")
arrow(d, (1230, 550), (1230, 700), color=(70, 130, 80), label="JDBC")

d.rounded_rectangle((50, 825, 1450, 875), radius=8, fill=(245, 248, 252), outline=(180, 195, 210), width=2)
d.text((70, 838), "Fleches bleues/violettes : appels HTTP reels (RestTemplate). Fleches vertes : JDBC vers une base H2 dediee. Aucune jointure inter-bases.",
       font=f(15), fill=(35, 55, 75))
im.save(os.path.join(OUT, "07_architecture_microservices.png"))

# ---------- Diagramme de sequence ----------
im2 = Image.new("RGB", (1600, 1040), "white")
d2 = ImageDraw.Draw(im2)
d2.text((40, 18), "Sequence reelle d'une commande confirme (tests HTTP du 18/12/2026)", font=f(26, True), fill=(20, 45, 75))
names = ["Client", "api-gateway", "order-service", "catalog-service", "notification-service"]
xs = [120, 430, 740, 1050, 1360]
for x, n in zip(xs, names):
    d2.rounded_rectangle((x - 105, 65, x + 105, 110), radius=8, fill=(225, 238, 250), outline=(35, 70, 110), width=2)
    center_text(d2, (x - 105, 65, x + 105, 110), n, f(16, True))
    d2.line([(x, 110), (x, 910)], fill=(170, 185, 200), width=2)

messages = [
    (0, 1, 150, "POST /api/commandes", False),
    (1, 2, 225, "POST /api/commandes (proxy)", False),
    (2, 3, 300, "GET /api/produits/2", False),
    (3, 2, 375, "200 {prix: 49.90, stock: 40}", True),
    (2, 3, 450, "POST /api/produits/2/reservations", False),
    (3, 2, 525, "200 {stockRestant: 38}", True),
    (2, 4, 600, "POST /api/notifications (CONFIRMEE)", False),
    (4, 2, 675, "201 accuse recu", True),
    (2, 1, 750, "201 {statut: CONFIRMEE}", True),
    (1, 0, 825, "201 JSON au client", True),
]
for src, dst, y, label, ret in messages:
    a = xs[src] + (105 if src < dst else -105)
    b = xs[dst] + (-105 if src < dst else 105)
    arrow(d2, (a, y), (b, y), color=(110, 125, 145) if ret else (25, 85, 150), label=label, dashed=ret, width=2)

d2.rounded_rectangle((250, 935, 1350, 1010), radius=10, fill=(255, 245, 230), outline=(190, 140, 80), width=2)
d2.text((275, 950), "Branche REFUSEE (stock 12 < 9999) : GET catalogue -> POST /api/notifications(REFUSEE) -> 409, sans reservation de stock.",
        font=f(16), fill=(90, 55, 20))
im2.save(os.path.join(OUT, "08_sequence_echanges.png"))

print("diagrammes generes :", os.path.join(OUT, "07_architecture_microservices.png"), os.path.join(OUT, "08_sequence_echanges.png"))
