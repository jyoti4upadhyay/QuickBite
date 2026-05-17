package com.quickbite.restaurant.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperatingHourRequest {

    private DayOfWeek dayOfWeek;   // MONDAY, TUESDAY...
    private LocalTime openTime;    // 09:00
    private LocalTime closeTime;   // 22:00
    private Boolean isClosed;      // true if closed that day
}
