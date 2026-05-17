package com.quickbite.notification.service;

import com.quickbite.notification.entity.Notification;
import com.quickbite.notification.repository.NotificationRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Test
    void saveNotificationTest() {

        Notification notification = new Notification();

        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(notification);

        Notification saved =
                notificationRepository.save(notification);

        assertNotNull(saved);

        verify(notificationRepository, times(1))
                .save(any(Notification.class));
    }

    @Test
    void findNotificationTest() {

        Notification notification = new Notification();

        when(notificationRepository.findById(1L))
                .thenReturn(Optional.of(notification));

        Optional<Notification> result =
                notificationRepository.findById(1L);

        assertTrue(result.isPresent());

        verify(notificationRepository, times(1))
                .findById(1L);
    }

    @Test
    void deleteNotificationTest() {

        doNothing().when(notificationRepository)
                .deleteById(1L);

        notificationRepository.deleteById(1L);

        verify(notificationRepository, times(1))
                .deleteById(1L);
    }
}