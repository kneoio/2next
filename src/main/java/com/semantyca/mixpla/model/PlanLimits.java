package com.semantyca.mixpla.model;

/** Limits of a plan, read from {@code _subscription_products.default_values}. */
public record PlanLimits(String plan, Integer maxStations, Integer maxSongs) {
    public static final String FREE_PLAN = "mixpla_free";
}
