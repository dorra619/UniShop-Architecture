package tn.unishop.rest.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import tn.unishop.rest.domain.Commande;
import tn.unishop.rest.domain.LigneCommande;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/** Regroupe toutes les opérations d'écriture de la commande (inchangées par rapport à l'original). */
@Repository
public class CommandeRepository {
    private final JdbcTemplate jdbc;

    public CommandeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record PrixEtStock(BigDecimal prix, int stock) {
    }

    public Optional<PrixEtStock> findPrixEtStockForUpdate(int produitId) {
        return jdbc.query("SELECT prix, stock FROM Produit WHERE id = ? FOR UPDATE",
                (rs, n) -> new PrixEtStock(rs.getBigDecimal("prix"), rs.getInt("stock")), produitId)
                .stream().findFirst();
    }

    public int insererClient(String nom, String email) {
        KeyHolder cle = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Client(nom, email) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nom.trim());
            ps.setString(2, email.trim());
            return ps;
        }, cle);
        return cle.getKey().intValue();
    }

    public int insererCommande(int clientId, BigDecimal montantTotal) {
        KeyHolder cle = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Commande(client_id, montant_total) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, clientId);
            ps.setBigDecimal(2, montantTotal);
            return ps;
        }, cle);
        return cle.getKey().intValue();
    }

    public void insererLigne(int commandeId, int produitId, int quantite, BigDecimal prixUnitaire) {
        jdbc.update("INSERT INTO LigneCommande(commande_id, produit_id, quantite, prix_unitaire) "
                        + "VALUES (?, ?, ?, ?)",
                commandeId, produitId, quantite, prixUnitaire);
    }

    public int decrementerStock(int produitId, int quantite) {
        return jdbc.update("UPDATE Produit SET stock = stock - ? WHERE id = ? AND stock >= ?",
                quantite, produitId, quantite);
    }

    /** Nom du client d'une commande, récupéré par jointure pour ne pas exposer l'entité Client. */
    public Optional<String> findNomClient(int commandeId) {
        return jdbc.query("SELECT cl.nom FROM Client cl JOIN Commande co ON co.client_id = cl.id "
                        + "WHERE co.id = ?", (rs, n) -> rs.getString("nom"), commandeId)
                .stream().findFirst();
    }

    public Optional<Commande> findById(int id) {
        List<Commande> commandes = jdbc.query(
                "SELECT id, client_id, date_commande, statut, montant_total FROM Commande WHERE id = ?",
                (rs, n) -> new Commande(rs.getInt("id"), rs.getInt("client_id"),
                        rs.getTimestamp("date_commande").toLocalDateTime(),
                        rs.getString("statut"), rs.getBigDecimal("montant_total"), List.of()), id);
        if (commandes.isEmpty()) return Optional.empty();
        Commande c = commandes.get(0);
        List<LigneCommande> lignes = jdbc.query(
                "SELECT commande_id, produit_id, quantite, prix_unitaire FROM LigneCommande WHERE commande_id = ?",
                (rs, n) -> new LigneCommande(rs.getInt("commande_id"), rs.getInt("produit_id"),
                        rs.getInt("quantite"), rs.getBigDecimal("prix_unitaire")), id);
        return Optional.of(new Commande(c.id(), c.clientId(), c.dateCommande(), c.statut(),
                c.montantTotal(), lignes));
    }
}
