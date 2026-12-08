package itu.org.gestionstock.model.achat;

import itu.org.gestionstock.model.auth.Utilisateur;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Notification Achat - Système de notifications pour le workflow achats
 */
@Entity
@Table(name = "notification_achat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notification")
    private Long idNotification;

    @Column(name = "type_notification", length = 50, nullable = false)
    private String typeNotification; // DA_SOUMISE, BC_A_SIGNER, STOCK_VERIFIE, BUDGET_INSUFFISANT

    @Column(name = "titre", length = 200, nullable = false)
    private String titre;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Builder.Default
    @Column(name = "priorite", length = 20)
    private String priorite = "NORMALE"; // BASSE, NORMALE, HAUTE, URGENTE

    @Builder.Default
    @Column(name = "lue")
    private Boolean lue = false;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;

    @Column(name = "document_type", length = 30)
    private String documentType;

    @Column(name = "document_id")
    private Long documentId;

    @Column(name = "lien_action", length = 500)
    private String lienAction;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "expire_at")
    private LocalDateTime expireAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id", nullable = false)
    private Utilisateur destinataire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emetteur_id")
    private Utilisateur emetteur;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    /**
     * Marque la notification comme lue
     */
    public void markAsRead() {
        this.lue = true;
        this.dateLecture = LocalDateTime.now();
    }
}
