package tn.unishop.notification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.notification.dto.NotificationRequestDTO;
import tn.unishop.notification.dto.NotificationResponseDTO;
import tn.unishop.notification.repository.NotificationRepository;

/** Domaine Notification : persistance idempotente des evenements recus. */
@Service
public class NotificationService {
    private static final Logger LOG = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) { this.repository = repository; }

    @Transactional
    public NotificationResponseDTO enregistrer(NotificationRequestDTO req) {
        LOG.info("[NOTIF] evenement recu : ref={}, statut={}, client={}, montant={}",
                req.commandeRef(), req.statut(), req.clientNom(), req.montantTotal());

        if (repository.existe(req.commandeRef())) {
            LOG.info("[NOTIF] deja persiste (idempotence) : ref={}", req.commandeRef());
            return repository.trouverParReference(req.commandeRef()).orElseThrow();
        }
        int id = repository.inserer(req);
        LOG.info("[NOTIF] persiste : id={}, ref={}", id, req.commandeRef());
        return repository.trouverParReference(req.commandeRef()).orElseThrow();
    }

    public NotificationResponseDTO consulter(String reference) {
        return repository.trouverParReference(reference)
                .orElseThrow(() -> new RuntimeException("Notification introuvable : ref=" + reference));
    }

    public java.util.List<NotificationResponseDTO> lister() { return repository.lister(); }

    public int compter() { return repository.compter(); }
}
