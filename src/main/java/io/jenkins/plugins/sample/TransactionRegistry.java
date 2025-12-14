package io.jenkins.plugins.sample;

import hudson.model.TaskListener;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class TransactionRegistry {

    private final Deque<String> executedTransactions = new ArrayDeque<>();
    private final Map<String, Integer> systemState = new HashMap<>();

    public TransactionRegistry() {
        systemState.put("configValue", 100);
    }

    // Register a successful transaction (and modify a mock "system" variable)
    public void add(String message, TaskListener listener) {
        executedTransactions.push(message);

        int currentValue = systemState.get("configValue");
        int newValue = currentValue + 10;
        systemState.put("configValue", newValue);

        listener.getLogger().println("Applied transaction: " + message +
                " | configValue changed to: " + newValue);
    }

    // Rollback all executed transactions in reverse order
    public void rollback(TaskListener listener) {
        listener.getLogger().println("=== Starting rollback of previous transactions ===");

        while (!executedTransactions.isEmpty()) {
            String msg = executedTransactions.pop();

            int currentValue = systemState.get("configValue");
            int rolledBackValue = currentValue - 10;
            systemState.put("configValue", rolledBackValue);

            listener.getLogger().println("Rollback executed for: " + msg +
                    " | configValue reverted to: " + rolledBackValue);
        }

        listener.getLogger().println("Rollback complete. Final configValue: " + systemState.get("configValue"));
    }
}
