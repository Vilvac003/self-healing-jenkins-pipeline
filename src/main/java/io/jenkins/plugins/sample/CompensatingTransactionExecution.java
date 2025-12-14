package io.jenkins.plugins.sample;

import hudson.model.TaskListener;
import org.jenkinsci.plugins.workflow.steps.*;

import java.io.Serializable;

public class CompensatingTransactionExecution extends StepExecution implements Serializable {

    private final CompensatingTransactionStep step;
    private transient TaskListener listener;

    public CompensatingTransactionExecution(CompensatingTransactionStep step, StepContext context) {
        super(context);
        this.step = step;
    }

    @Override
    public boolean start() throws Exception {
        listener = getContext().get(TaskListener.class);
        listener.getLogger().println("[CTP] Starting compensating transaction: " + step.getName());

        // Create a new compensation context
        CompTransactionContext ctx = new CompTransactionContext();

        // Run the pipeline block asynchronously
        getContext()
            .newBodyInvoker()
            .withCallback(new CompensatingTransactionCallback(ctx, listener))
            .start();

        return false; // asynchronous execution
    }

    @Override
    public void stop(Throwable cause) throws Exception {
        getContext().onFailure(cause);
    }

    /**
     * Callback for handling the result of the body execution.
     */
    private static class CompensatingTransactionCallback extends BodyExecutionCallback {
        private final CompTransactionContext ctx;
        private final TaskListener listener;

        CompensatingTransactionCallback(CompTransactionContext ctx, TaskListener listener) {
            this.ctx = ctx;
            this.listener = listener;
        }

        @Override
        public void onStart(StepContext context) {
            // Set the transaction context for the current thread
            CompTransactionContext.setCurrent(ctx);
        }

        @Override
        public void onSuccess(StepContext context, Object result) {
            listener.getLogger().println("[CTP] Transaction completed successfully");
            CompTransactionContext.setCurrent(null); // clean up
            try {
                context.onSuccess(result);
            } catch (Exception e) {
                e.printStackTrace(listener.getLogger());
            }
        }

        @Override
        public void onFailure(StepContext context, Throwable t) {
            listener.getLogger().println("[CTP] Transaction failed: " + t.getMessage());
            listener.getLogger().println("[CTP] Running compensation steps in reverse order...");
            ctx.runCompensations();
            CompTransactionContext.setCurrent(null); // clean up
            try {
                context.onFailure(t);
            } catch (Exception e) {
                e.printStackTrace(listener.getLogger());
            }
        }
    }
}