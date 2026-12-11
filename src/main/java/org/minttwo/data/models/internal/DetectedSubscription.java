package org.minttwo.data.models.internal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DetectedSubscription {
    private String title;
    private Double amount;
    private String category;
    private int monthlyCount;
}