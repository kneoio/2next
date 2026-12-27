package com.semantyca.mixpla.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.semantyca.core.repository.AsyncRepository;
import com.semantyca.mixpla.model.MixplaUserSubscription;
import com.semantyca.mixpla.model.PlanLimits;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import io.vertx.core.json.JsonObject;
import io.vertx.mutiny.sqlclient.Pool;
import io.vertx.mutiny.sqlclient.Row;
import io.vertx.mutiny.sqlclient.Tuple;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class UserSubscriptionRepository extends AsyncRepository {

    private static final String TABLE = "mixpla__user_subscriptions";

    protected UserSubscriptionRepository() {
        super(null, null, null);
    }

    @Inject
    public UserSubscriptionRepository(Pool client, ObjectMapper mapper) {
        super(client, mapper, null);
    }

    public Uni<List<MixplaUserSubscription>> findByUserId(Long userId) {
        String sql = String.format("SELECT * FROM %s WHERE user_id=$1 ORDER BY reg_date DESC", TABLE);
        return client.preparedQuery(sql)
                .execute(Tuple.of(userId))
                .onItem().transformToMulti(rows -> Multi.createFrom().iterable(rows))
                .onItem().transform(this::fromRow)
                .collect().asList();
    }

    public Uni<MixplaUserSubscription> findActiveByUserId(Long userId) {
        String sql = String.format("SELECT * FROM %s WHERE user_id=$1 AND active=true", TABLE);
        return client.preparedQuery(sql)
                .execute(Tuple.of(userId))
                .onItem().transform(rows -> {
                    var it = rows.iterator();
                    return it.hasNext() ? fromRow(it.next()) : null;
                });
    }

    /**
     * Limits of the plan the user is on: the active subscription's plan, or the Free plan without one.
     * A plan that has no product row has no limits, which callers treat as nothing allowed.
     */
    public Uni<PlanLimits> findPlanLimits(Long userId) {
        String sql = """
                SELECT plan.identifier, p.default_values
                FROM (SELECT COALESCE(
                        (SELECT subscription_type FROM mixpla__user_subscriptions WHERE user_id=$1 AND active=true),
                        $2) AS identifier) plan
                LEFT JOIN _subscription_products p ON p.identifier = plan.identifier
                """;
        return client.preparedQuery(sql)
                .execute(Tuple.of(userId, PlanLimits.FREE_PLAN))
                .onItem().transform(rows -> {
                    Row row = rows.iterator().next();
                    JsonObject values = row.getJsonObject("default_values");
                    return new PlanLimits(row.getString("identifier"),
                            limit(values, "maxStations"), limit(values, "maxSongs"));
                });
    }

    private static Integer limit(JsonObject values, String key) {
        Object value = values != null ? values.getValue(key) : null;
        if (value == null) return null;
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private MixplaUserSubscription fromRow(Row row) {
        MixplaUserSubscription userSubscription = new MixplaUserSubscription();
        userSubscription.setId(row.getUUID("id"));
        userSubscription.setUserId(row.getLong("user_id"));
        userSubscription.setStripeCustomerId(row.getString("stripe_customer_id"));
        userSubscription.setStripeSubscriptionId(row.getString("stripe_subscription_id"));
        userSubscription.setSubscriptionType(row.getString("subscription_type"));
        userSubscription.setSubscriptionStatus(row.getString("subscription_status"));
        var trialEnd = row.getOffsetDateTime("trial_end");
        if (trialEnd != null) userSubscription.setTrialEnd(trialEnd.toZonedDateTime());
        var periodStart = row.getOffsetDateTime("current_period_start");
        if (periodStart != null) userSubscription.setCurrentPeriodStart(periodStart.toZonedDateTime());
        var periodEnd = row.getOffsetDateTime("current_period_end");
        if (periodEnd != null) userSubscription.setCurrentPeriodEnd(periodEnd.toZonedDateTime());
        var cancelAt = row.getOffsetDateTime("cancel_at");
        if (cancelAt != null) userSubscription.setCancelAt(cancelAt.toZonedDateTime());
        var canceledAt = row.getOffsetDateTime("canceled_at");
        if (canceledAt != null) userSubscription.setCanceledAt(canceledAt.toZonedDateTime());
        userSubscription.setActive(Boolean.TRUE.equals(row.getBoolean("active")));
        userSubscription.setSupportLevel(row.getShort("support_level"));
        return userSubscription;
    }

}
