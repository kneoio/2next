package com.semantyca.mixpla.model;

import com.semantyca.core.model.UserSubscription;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;

@Setter
@Getter
public class MixplaUserSubscription extends UserSubscription {
    private ZonedDateTime currentPeriodStart;
    private ZonedDateTime currentPeriodEnd;
    private ZonedDateTime cancelAt;
    private ZonedDateTime canceledAt;
    private short supportLevel;
}