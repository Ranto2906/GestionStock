package itu.org.gestionstock.repository.achat;

import itu.org.gestionstock.model.achat.NotificationAchat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationAchatRepository extends JpaRepository<NotificationAchat, Long> {

    @Query("SELECT n FROM NotificationAchat n WHERE n.destinataire.idUtilisateur = :utilisateurId " +
           "AND n.lue = false ORDER BY n.createdAt DESC")
    List<NotificationAchat> findByDestinataireAndNonLues(@Param("utilisateurId") Long utilisateurId);

    @Query("SELECT COUNT(n) FROM NotificationAchat n WHERE n.destinataire.idUtilisateur = :utilisateurId AND n.lue = false")
    long countByDestinataireAndNonLues(@Param("utilisateurId") Long utilisateurId);

    @Query(value = "SELECT n FROM NotificationAchat n WHERE n.destinataire.idUtilisateur = :utilisateurId " +
           "ORDER BY n.createdAt DESC")
    List<NotificationAchat> findByDestinataire(@Param("utilisateurId") Long utilisateurId);

    @Modifying
    @Query("UPDATE NotificationAchat n SET n.lue = true, n.dateLecture = :dateLecture " +
           "WHERE n.destinataire.idUtilisateur = :utilisateurId AND n.lue = false")
    void marquerToutesCommeLues(@Param("utilisateurId") Long utilisateurId, @Param("dateLecture") LocalDateTime dateLecture);

    @Modifying
    @Query("DELETE FROM NotificationAchat n WHERE n.lue = true AND n.createdAt < :dateLimite")
    void deleteAnciennesNotificationsLues(@Param("dateLimite") LocalDateTime dateLimite);

    List<NotificationAchat> findByTypeNotificationAndDocumentId(String typeNotification, Long documentId);

    @Query("SELECT n FROM NotificationAchat n WHERE n.destinataire.idUtilisateur = :utilisateurId " +
           "AND n.typeNotification = :type AND n.lue = false")
    List<NotificationAchat> findByDestinataireAndType(
        @Param("utilisateurId") Long utilisateurId, 
        @Param("type") String type);
}
