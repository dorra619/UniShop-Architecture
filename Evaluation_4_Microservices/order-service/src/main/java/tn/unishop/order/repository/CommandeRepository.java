package tn.unishop.order.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import tn.unishop.order.dto.CommandeResponseDTO;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

/** Acces SQL exclusif au domaine Commande (base H2 dediee). */
@Repository
public class CommandeRepository {
    private final JdbcTemplate jdbc;

    public CommandeRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int inserer(String reference, String nom, String email, int produitId, String produitNom,
                       int quantite, BigDecimal montant, String statut, String motif) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO commande(reference,client_nom,client_email,produit_id,produit_nom,quantite,montant_total,statut,motif,notification_envoyee) VALUES (?,?,?,?,?,?,?,?,?,FALSE)",
                    new String[]{"ID"});
            ps.setString(1, reference); ps.setString(2, nom); ps.setString(3, email);
            ps.setInt(4, produitId); ps.setString(5, produitNom); ps.setInt(6, quantite);
            ps.setBigDecimal(7, montant); ps.setString(8, statut); ps.setString(9, motif == null ? "" : motif);
            return ps;
        }, kh);
        Number key = kh.getKey();
        if (key == null) throw new IllegalStateException("Cle de commande non generee.");
        return key.intValue();
    }

    public Optional<CommandeResponseDTO> trouver(int id) {
        List<CommandeResponseDTO> r = jdbc.query(
                "SELECT id,reference,statut,montant_total,client_nom,produit_nom,quantite,motif,notification_envoyee FROM commande WHERE id=?",
                (rs, i) -> new CommandeResponseDTO(rs.getInt("id"), rs.getString("reference"), rs.getString("statut"),
                        rs.getBigDecimal("montant_total"), rs.getString("client_nom"), rs.getString("produit_nom"),
                        rs.getInt("quantite"), rs.getString("motif"), rs.getBoolean("notification_envoyee")), id);
        return r.stream().findFirst();
    }

    public void mettreAJour(int id, String statut, String motif, boolean notificationEnvoyee) {
        jdbc.update("UPDATE commande SET statut=?, motif=?, notification_envoyee=? WHERE id=?",
                statut, motif == null ? "" : motif, notificationEnvoyee, id);
    }

    public void marquerNotification(int id, boolean envoyee) {
        jdbc.update("UPDATE commande SET notification_envoyee=? WHERE id=?", envoyee, id);
    }

    public int compter() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM commande", Integer.class);
        return n == null ? 0 : n;
    }
}
