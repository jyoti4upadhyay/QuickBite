package com.quickbite.restaurant.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalRequest {

    private Boolean approved;   // true = approve, false = reject
    private String note;        // optional admin note (reason)
}
