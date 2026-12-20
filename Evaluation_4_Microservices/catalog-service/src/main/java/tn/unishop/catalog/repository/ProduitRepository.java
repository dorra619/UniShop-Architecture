package tn.unishop.catalog.repository;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tn.unishop.catalog.dto.ProduitDTO;
import tn.unishop.catalog.dto.ReservationResponseDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Acces SQL exclusif au domaine Catalogue. Aucune autre base n'est utilisee par ce service. */
@Repository
public class ProduitRepository {
    private final JdbcTemplate jdbc;

    public ProduitRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<ProduitDTO> lister() {
        return jdbc.query("SELECT id,nom,description,prix,categorie,stock FROM produit ORDER BY nom",
                (rs, i) -> new ProduitDTO(rs.getInt("id"), rs.getString("nom"), rs.getString("description"),
                        rs.getBigDecimal("prix"), rs.getString("categorie"), rs.getInt("stock")));
    }

    public Optional<ProduitDTO> trouver(int id) {
        List<ProduitDTO> r = jdbc.query("SELECT id,nom,description,prix,categorie,stock FROM produit WHERE id=?",
                (rs, i) -> new ProduitDTO(rs.getInt("id"), rs.getString("nom"), rs.getString("description"),
                        rs.getBigDecimal("prix"), rs.getString("categorie"), rs.getInt("stock")), id);
        return r.stream().findFirst();
    }

    public List<ProduitDTO> rechercher(String terme) {
        String like = "%" + terme.trim().toLowerCase() + "%";
        return jdbc.query("SELECT id,nom,description,prix,categorie,stock FROM produit WHERE LOWER(nom) LIKE ? OR LOWER(categorie) LIKE ? ORDER BY nom",
                (rs, i) -> new ProduitDTO(rs.getInt("id"), rs.getString("nom"), rs.getString("description"),
                        rs.getBigDecimal("prix"), rs.getString("categorie"), rs.getInt("stock")), like, like);
    }

    public boolean reserverStock(int id, int quantite) {
        return jdbc.update("UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?", quantite, id, quantite) == 1;
    }

    public int stockRestant(int id) {
        Integer v = jdbc.queryForObject("SELECT stock FROM produit WHERE id=?", Integer.class, id);
        return v == null ? 0 : v;
    }

    public Optional<ReservationResponseDTO> findReservation(String commandeRef) {
        List<ReservationResponseDTO> r = jdbc.query(
                "SELECT produit_id,quantite,stock_restant,commande_ref FROM reservation WHERE commande_ref=?",
                (rs, i) -> new ReservationResponseDTO(rs.getInt("produit_id"), rs.getInt("quantite"),
                        rs.getInt("stock_restant"), rs.getString("commande_ref"), true), commandeRef);
        return r.stream().findFirst();
    }

    public boolean insererReservation(String commandeRef, int produitId, int quantite, int stockRestant) {
        try {
            jdbc.update("INSERT INTO reservation(commande_ref,produit_id,quantite,stock_restant) VALUES (?,?,?,?)",
                    commandeRef, produitId, quantite, stockRestant);
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }
}
