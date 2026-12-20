package tn.unishop.rest.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import tn.unishop.rest.domain.Produit;

import java.util.List;
import java.util.Optional;

/** Couche d'accès aux données : toute la SQL est regroupée ici (plus de SQL dans les contrôleurs). */
@Repository
public class ProduitRepository {
    private static final String SELECT = "SELECT id, nom, description, prix, categorie, stock FROM Produit";

    private final JdbcTemplate jdbc;
    private final RowMapper<Produit> mapper = (rs, rowNum) -> new Produit(
            rs.getInt("id"), rs.getString("nom"), rs.getString("description"),
            rs.getBigDecimal("prix"), rs.getString("categorie"), rs.getInt("stock"));

    public ProduitRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Produit> findAll() {
        return jdbc.query(SELECT + " ORDER BY nom", mapper);
    }

    public List<Produit> rechercher(String terme) {
        String motif = "%" + terme.trim() + "%";
        return jdbc.query(SELECT + " WHERE nom LIKE ? OR categorie LIKE ? ORDER BY nom",
                mapper, motif, motif);
    }

    public Optional<Produit> findById(int id) {
        return jdbc.query(SELECT + " WHERE id = ?", mapper, id).stream().findFirst();
    }

    /** Verrouille la ligne le temps de la transaction pour éviter les ventes en sur-stock. */
    public Optional<Produit> findByIdForUpdate(int id) {
        return jdbc.query(SELECT + " WHERE id = ? FOR UPDATE", mapper, id).stream().findFirst();
    }
}
