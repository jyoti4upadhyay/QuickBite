package com.quickbite.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Represents a restaurant's operating window for one day of the week.
 * A restaurant may have multiple entries per day (split shifts).
 */
@Entity
@Table(
        name = "operating_hours",
        indexes = {
                @Index(name = "idx_oh_restaurant_day", columnList = "restaurant_id,day_of_week")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class OperatingHour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private DayOfWeek dayOfWeek;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    @Column(name = "is_closed", nullable = false)
    @Builder.Default
    private Boolean isClosed = false;    // true = holiday / day off

    // ── Helper ──────────────────────────────────────────────────────────────

    public boolean isOpenAt(LocalTime time) {
        if (Boolean.TRUE.equals(isClosed)) return false;
        return !time.isBefore(openTime) && !time.isAfter(closeTime);
    }
}