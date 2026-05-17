package com.quickbite.notification.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UnreadCountResponse {
    private Long recipientId;
    private long unreadCount;
}