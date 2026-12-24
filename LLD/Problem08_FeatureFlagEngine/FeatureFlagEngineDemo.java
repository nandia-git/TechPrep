package lld.featureflag;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.CRC32;

record UserContext(String userId, String country, String tier) {}

// Specification / Composite Pattern for Boolean Rule ASTs
interface Rule {
    boolean evaluate(UserContext ctx);
}

record CountryRule(Set<String> allowedCountries) implements Rule {
    @Override public boolean evaluate(UserContext ctx) { return allowedCountries.contains(ctx.country()); }
}

record TierRule(String requiredTier) implements Rule {
    @Override public boolean evaluate(UserContext ctx) { return requiredTier.equals(ctx.tier()); }
}

record PercentageRolloutRule(String flagKey, int percentage) implements Rule {
    @Override
    public boolean evaluate(UserContext ctx) {
        CRC32 crc = new CRC32();
        crc.update((flagKey + ":" + ctx.userId()).getBytes(StandardCharsets.UTF_8));
        int bucket = (int) (crc.getValue() % 100);
        return bucket < percentage;
    }
}

record AndRule(List<Rule> children) implements Rule {
    @Override public boolean evaluate(UserContext ctx) { return children.stream().allMatch(r -> r.evaluate(ctx)); }
}

record OrRule(List<Rule> children) implements Rule {
    @Override public boolean evaluate(UserContext ctx) { return children.stream().anyMatch(r -> r.evaluate(ctx)); }
}

// Lock-free hot-reloading snapshot using AtomicReference<Map<...>> (zero read locks!)
class FeatureFlagEngine {
    private final AtomicReference<Map<String, Rule>> snapshot = new AtomicReference<>(Map.of());

    public void reloadConfig(Map<String, Rule> newFlags) {
        snapshot.set(Map.copyOf(newFlags)); // Atomic pointer swap!
    }

    public boolean isEnabled(String flagKey, UserContext ctx) {
        Rule rule = snapshot.get().get(flagKey);
        return rule != null && rule.evaluate(ctx);
    }
}

public class FeatureFlagEngineDemo {
    public static void main(String[] args) {
        FeatureFlagEngine engine = new FeatureFlagEngine();
        Rule indiaProOrRollout = new AndRule(List.of(
            new CountryRule(Set.of("IN")),
            new OrRule(List.of(
                new TierRule("PRO"),
                new PercentageRolloutRule("upi-turbo", 25)
            ))
        ));
        engine.reloadConfig(Map.of("upi-turbo", indiaProOrRollout));

        UserContext proIndian = new UserContext("u-1", "IN", "PRO");
        UserContext usPro = new UserContext("u-2", "US", "PRO");
        if (!engine.isEnabled("upi-turbo", proIndian)) throw new AssertionError("IN PRO should be enabled");
        if (engine.isEnabled("upi-turbo", usPro)) throw new AssertionError("US PRO should be disabled");

        // Verify deterministic consistent bucketing for free Indian users (~25%)
        int enabledCount = 0;
        for (int i = 0; i < 1000; i++) {
            UserContext u = new UserContext("free-" + i, "IN", "FREE");
            boolean first = engine.isEnabled("upi-turbo", u);
            boolean second = engine.isEnabled("upi-turbo", u);
            if (first != second) throw new AssertionError("Non-deterministic rollout!");
            if (first) enabledCount++;
        }
        if (enabledCount < 180 || enabledCount > 320) {
            throw new AssertionError("Rollout % skewed: " + enabledCount + "/1000");
        }
        System.out.println("PASS [FeatureFlagEngineDemo]: Boolean AST + lock-free hot reload + deterministic rollout (" + enabledCount + "/1000).");
    }
}
