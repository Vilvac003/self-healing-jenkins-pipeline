package io.jenkins.plugins.sample;

import java.util.ArrayDeque;
import java.util.Deque;

public class CompTransactionContext {

    // Thread-local to store the current context for the executing pipeline block
    private static final ThreadLocal<CompTransactionContext> CURRENT = new ThreadLocal<>();

    private final Deque<Runnable> compensationStack = new ArrayDeque<>();

    // Called by StepExecution before executing the block
    public static void setCurrent(CompTransactionContext ctx) {
        CURRENT.set(ctx);
    }

    public static CompTransactionContext getCurrent() {
        return CURRENT.get();
    }

    // Pipeline helper to register a compensation step
    public static void registerCompensation(Runnable compensation) {
        CompTransactionContext ctx = getCurrent();
        if (ctx == null) throw new IllegalStateException("No compensating transaction context active");
        ctx.register(compensation);
    }

    private void register(Runnable compensation) {
        compensationStack.push(compensation);
    }

    // Run compensations in reverse order
    public void runCompensations() {
        while (!compensationStack.isEmpty()) {
            try {
                compensationStack.pop().run();
            } catch (Exception e) {
                System.err.println("[CTP] Compensation failed: " + e.getMessage());
            }
        }
    }
}
