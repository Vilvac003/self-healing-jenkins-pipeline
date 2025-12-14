package io.jenkins.plugins.sample;

import hudson.model.TaskListener;
import org.jenkinsci.plugins.workflow.steps.*;

import java.io.Serializable;

public class CircuitBreakerExecution extends StepExecution implements Serializable {

    private final CircuitBreakerStep step;
    private transient TaskListener listener;

    public CircuitBreakerExecution(CircuitBreakerStep step, StepContext context) {
        super(context);
        this.step = step;
    }

    @Override
    public boolean start() throws Exception {
        listener = getContext().get(TaskListener.class);
        String key = step.getService();

        listener.getLogger().println("[selfheal] circuitBreaker step for service='" + key + "' checking state...");

        if (CircuitState.isOpen(key)) {
            listener.getLogger().println("[selfheal] Circuit breaker OPEN — skipping execution.");
            getContext().onSuccess(null);
            return true;
        }

        getContext().newBodyInvoker()
                .withCallback(new BodyExecutionCallback.TailCall() {
                    @Override
                    protected void finished(StepContext context) throws Exception {
                        CircuitState.recordSuccess(key);
                        listener.getLogger().println("[selfheal] Success — circuit CLOSED.");
                        context.onSuccess(null);
                    }

                    @Override
                    public void onFailure(StepContext context, Throwable t) {
                        try {
                            CircuitState.recordFailure(key, step.getMaxFailures(), step.getResetTimeout(), listener);
                        } catch (Exception e) {
                            listener.getLogger().println("[selfheal] Error recording failure: " + e.getMessage());
                        }
                        context.onFailure(t);
                    }
                })
                .start();

        return false;
    }

    @Override
    public void stop(Throwable cause) throws Exception {
        getContext().onFailure(cause);
    }
}
