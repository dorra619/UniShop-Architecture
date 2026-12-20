package tn.unishop.notification.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import tn.unishop.notification.dto.NotificationResponseDTO;
import tn.unishop.notification.dto.NotificationRequestDTO;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

/** Acces SQL exclusif au domaine Notification (base H2 dediee). */
@Repository
public class NotificationRepository {
    private final JdbcTemplate jdbc;

    public NotificationRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int inserer(NotificationRequestDTO req) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO notification(commande_ref,statut,client_nom,message,montant_total) VALUES (?,?,?,?,?)",
                    new String[]{"ID"});
            ps.setString(1, req.commandeRef());
            ps.setString(2, req.statut());
            ps.setString(3, req.clientNom() == null ? "" : req.clientNom());
            ps.setString(4, req.message() == null ? "" : req.message());
            ps.setBigDecimal(5, req.montantTotal());
            return ps;
        }, kh);
        Number key = kh.getKey();
        if (key == null) throw new IllegalStateException("Cle de notification non generee.");
        return key.intValue();
    }

    public List<NotificationResponseDTO> lister() {
        return jdbc.query(
                "SELECT id,commande_ref,statut,client_nom,message,montant_total,cree_le FROM notification ORDER BY id DESC",
                (rs, i) -> new NotificationResponseDTO(rs.getInt("id"), rs.getString("commande_ref"),
                        rs.getString("statut"), rs.getString("client_nom"), rs.getString("message"),
                        rs.getBigDecimal("montant_total"), rs.getString("cree_le"), "notification-service"));
    }

    public Optional<NotificationResponseDTO> trouverParReference(String reference) {
        List<NotificationResponseDTO> r = jdbc.query(
                "SELECT id,commande_ref,statut,client_nom,message,montant_total,cree_le FROM notification WHERE commande_ref=?",
                (rs, i) -> new NotificationResponseDTO(rs.getInt("id"), rs.getString("commande_ref"),
                        rs.getString("statut"), rs.getString("client_nom"), rs.getString("message"),
                        rs.getBigDecimal("montant_total"), rs.getString("cree_le"), "notification-service"), reference);
        return r.stream().findFirst();
    }

    public boolean existe(String reference) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE commande_ref=?", Integer.class, reference);
        return n != null && n > 0;
    }

    public int compter() {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM notification", Integer.class);
        return n == null ? 0 : n;
    }
}
