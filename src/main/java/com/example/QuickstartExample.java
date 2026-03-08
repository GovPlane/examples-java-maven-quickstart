package com.example;

import com.govplane.sdk.client.RuntimeClient;
import com.govplane.sdk.client.RuntimeClientConfig;
import com.govplane.sdk.types.*;

import java.util.Map;

/**
 * Quickstart example using gp-runtime-sdk via Maven Central.
 *
 * Run:
 *   export GP_BASE_URL=https://YOUR_TENANT.runtime.govplane.com/proj_YOUR_ID/prod
 *   export GP_RUNTIME_KEY=gprtk_YOUR_KEY
 *   mvn compile exec:java
 */
public class QuickstartExample {

    public static void main(String[] args) throws Exception {

        // ── 1. Configure ─────────────────────────────────────────────────────
        RuntimeClientConfig config = RuntimeClientConfig
                .builder(
                    System.getenv("GP_BASE_URL"),
                    System.getenv("GP_RUNTIME_KEY")
                )
                .pollMs(5_000)
                .burstPollMs(500)
                .burstDurationMs(30_000)
                .degradeAfterFailures(3)
                .traceDefaults(TraceOptions.ofLevel(TraceLevel.SAMPLED))
                .onDecisionTrace(evt ->
                    System.out.println("[trace] " + evt.traceId() + " sampled=" + evt.sampled())
                )
                .build();

        // ── 2. Build client ───────────────────────────────────────────────────
        RuntimeClient<RuntimeBundleV1> client = new RuntimeClient<>(config);

        // ── 3. React to bundle updates ────────────────────────────────────────
        client.onUpdate(result ->
            System.out.println("[update] etag=" + result.meta().etag()
                + " version=" + result.meta().bundleVersion())
        );

        // ── 4. Track status changes ───────────────────────────────────────────
        client.onStatus(status ->
            System.out.println("[status] " + switch (status) {
                case RuntimeStatus.Ok()        -> "ok";
                case RuntimeStatus.WarmingUp() -> "warming_up";
                case RuntimeStatus.Degraded d  -> "degraded (failures=" + d.consecutiveFailures() + ")";
            })
        );

        // ── 5. Start background polling ───────────────────────────────────────
        client.start();

        // ── 6. Block until first bundle (10 s default timeout) ───────────────
        System.out.println("Warming up…");
        client.warmStart();
        System.out.println("Warm.");

        // ── 7. Evaluate a policy decision ─────────────────────────────────────
        Target target = new Target("api", "public", "process-order");
        Map<String, Object> ctx = Map.of("country", "spain");

        Decision decision = client.evaluate(target, ctx);

        switch (decision) {
            case Decision.Allow a ->
                System.out.println("ALLOW  policy=" + a.policyKey() + " rule=" + a.ruleId());
            case Decision.Deny d ->
                System.out.println("DENY   reason=" + d.reason());
            case Decision.KillSwitch ks ->
                System.out.println("KILL_SWITCH  reason=" + ks.reason());
            case Decision.Throttle t ->
                System.out.println("THROTTLE  reason=" + t.reason());
            case Decision.Custom c ->
                System.out.println("CUSTOM  value=" + c.value());
        }

        // ── 8. Evaluate with explicit trace ───────────────────────────────────
        DecisionWithTrace withTrace = client.evaluateWithTrace(
                target, ctx, TraceOptions.ofLevel(TraceLevel.FULL));

        System.out.println("Decision: " + withTrace.decision().decision());
        if (withTrace.hasTrace()) {
            DecisionTrace trace = withTrace.trace();
            System.out.println("Trace ID: " + trace.traceId());
            System.out.println("Winner:   " + trace.winner());
        }

        // ── 9. Flush trace events and stop ────────────────────────────────────
        client.flushTraces().get();
        client.stop();
        System.out.println("Stopped.");
    }
}
