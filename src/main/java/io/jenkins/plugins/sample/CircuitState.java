package io.jenkins.plugins.sample;

import hudson.model.TaskListener;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CircuitState {
    private static final Map<String, State> circuits = new ConcurrentHashMap<>();

    private static class State {
        int failures;
        long openUntil = 0;
    }

    public static boolean isOpen(String key) {
        State s = circuits.get(key);
        return s != null && System.currentTimeMillis() < s.openUntil;
    }

    public static void recordFailure(String key, int maxFailures, int resetTimeout, TaskListener listener) {
        State s = circuits.computeIfAbsent(key, k -> new State());
        s.failures++;
        listener.getLogger().println("[selfheal] Failure " + s.failures + "/" + maxFailures);
        if (s.failures >= maxFailures) {
            s.openUntil = System.currentTimeMillis() + resetTimeout * 1000L;
            listener.getLogger().println("[selfheal] Circuit breaker OPEN for " + resetTimeout + "s");
        }
    }

    public static void recordSuccess(String key) {
        circuits.remove(key);
    }
}
