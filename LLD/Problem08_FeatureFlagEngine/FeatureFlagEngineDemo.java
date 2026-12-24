package lld.featureflag;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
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
    public static void main(String[] args) throws InterruptedException {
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

        // Multi-threaded lock-free stress test: 32 readers evaluate while writer hot-reloads 50 snapshots!
        ExecutorService pool = Executors.newFixedThreadPool(33);
        AtomicBoolean failed = new AtomicBoolean(false);
        CountDownLatch done = new CountDownLatch(33);
        Rule alwaysOff = new PercentageRolloutRule("upi-turbo", 0);

        pool.submit(() -> {
            try {
                for (int i = 0; i < 50; i++) {
                    engine.reloadConfig(Map.of("upi-turbo", (i % 2 == 0) ? indiaProOrRollout : alwaysOff));
                }
            } catch (Throwable t) { failed.set(true); } finally { done.countDown(); }
        });
        for (int r = 0; r < 32; r++) {
            final int id = r;
            pool.submit(() -> {
                try {
                    UserContext u = new UserContext("reader-" + id, "IN", "PRO");
                    for (int i = 0; i < 2000; i++) {
                        engine.isEnabled("upi-turbo", u); // Must never throw or see torn state
                    }
                } catch (Throwable t) { failed.set(true); } finally { done.countDown(); }
            });
        }
        done.await();
        pool.shutdown();
        if (failed.get()) throw new AssertionError("Concurrent hot-reload stress test failed!");
        System.out.println("PASS [FeatureFlagEngineDemo]: Boolean AST + 32-thread lock-free hot-reload stress + deterministic rollout (" + enabledCount + "/1000).");
    }
}
