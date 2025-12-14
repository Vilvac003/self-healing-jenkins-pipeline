package io.jenkins.plugins.sample;

import org.jenkinsci.plugins.workflow.steps.*;
import hudson.Extension;
import hudson.model.TaskListener;
import org.kohsuke.stapler.DataBoundConstructor;

import java.io.Serializable;
import java.util.Set;

public class CompensatingTransactionsStep extends Step implements Serializable {

    private final String message;
    private final boolean fail;

    // Keep a registry across multiple steps in the same pipeline
    private static final ThreadLocal<TransactionRegistry> registry = ThreadLocal.withInitial(TransactionRegistry::new);

    @DataBoundConstructor
    public CompensatingTransactionsStep(String message, boolean fail) {
        this.message = message;
        this.fail = fail;
    }

    public String getMessage() {
        return message;
    }

    public boolean isFail() {
        return fail;
    }

    @Override
    public StepExecution start(StepContext context) throws Exception {
        return new Execution(this, context);
    }

    public static class Execution extends SynchronousNonBlockingStepExecution<Void> {
        private final transient CompensatingTransactionsStep step;

        protected Execution(CompensatingTransactionsStep step, StepContext context) {
            super(context);
            this.step = step;
        }

        @Override
        protected Void run() throws Exception {
            TaskListener listener = getContext().get(TaskListener.class);
            TransactionRegistry txRegistry = registry.get();

            listener.getLogger().println("=== Compensating Transactions Step ===");
            listener.getLogger().println("Executing transaction: " + step.getMessage());

            try {
                if (step.isFail()) {
                    throw new RuntimeException("Transaction failed!");
                }
                txRegistry.add(step.getMessage(), listener); // pass listener
                listener.getLogger().println("Transaction executed successfully.");
            } catch (Exception e) {
                listener.getLogger().println("Transaction failed! Rolling back all previous transactions...");
                txRegistry.rollback(listener);
                throw e; // fail the build
            }

            return null;
        }

        private static final long serialVersionUID = 1L;
    }

    @Extension
    public static final class DescriptorImpl extends StepDescriptor {

        @Override
        public String getFunctionName() {
            return "compensatingTransactions";
        }

        @Override
        public String getDisplayName() {
            return "Run Compensating Transactions (with rollback registry)";
        }

        @Override
        public Set<? extends Class<?>> getRequiredContext() {
            return Set.of(TaskListener.class);
        }
    }
}
