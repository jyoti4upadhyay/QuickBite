package com.quickbite.notification.repository;

import com.quickbite.notification.entity.Notification;
import com.quickbite.notification.entity.NotificationChannel;
import com.quickbite.notification.entity.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // ── Fetch by recipient ────────────────────────────────────────────────────

    /** All notifications for a user, newest first (for notification centre) */
    List<Notification> findByRecipientIdOrderBySentAtDesc(Long recipientId);

    /** Paginated — production always pages */
    Page<Notification> findByRecipientIdOrderBySentAtDesc(Long recipientId, Pageable pageable);

    /** Only unread in-app notifications for a user */
    List<Notification> findByRecipientIdAndIsReadFalseAndChannelOrderBySentAtDesc(
            Long recipientId, NotificationChannel channel);

    /** Only unread notifications (any channel) */
    List<Notification> findByRecipientIdAndIsReadFalseOrderBySentAtDesc(Long recipientId);

    // ── Count unread (badge count) ────────────────────────────────────────────

    long countByRecipientIdAndIsReadFalseAndChannel(Long recipientId, NotificationChannel channel);

    long countByRecipientIdAndIsReadFalse(Long recipientId);

    // ── By type / related entity ──────────────────────────────────────────────

    List<Notification> findByRecipientIdAndTypeOrderBySentAtDesc(Long recipientId, NotificationType type);

    List<Notification> findByRelatedIdAndRelatedType(Long relatedId, String relatedType);

    // ── Mark as read (batch) ──────────────────────────────────────────────────

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :now " +
            "WHERE n.notificationId = :id AND n.recipientId = :recipientId")
    int markAsRead(@Param("id") Long notificationId,
                   @Param("recipientId") Long recipientId,
                   @Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :now " +
            "WHERE n.recipientId = :recipientId AND n.isRead = false")
    int markAllAsRead(@Param("recipientId") Long recipientId,
                      @Param("now") LocalDateTime now);

    // ── Admin ─────────────────────────────────────────────────────────────────

    Page<Notification> findAllByOrderBySentAtDesc(Pageable pageable);

    Page<Notification> findByTypeOrderBySentAtDesc(NotificationType type, Pageable pageable);

    // ── Cleanup ───────────────────────────────────────────────────────────────

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.sentAt < :cutoff AND n.isRead = true")
    int deleteOldReadNotifications(@Param("cutoff") LocalDateTime cutoff);
}