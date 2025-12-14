package io.jenkins.plugins.sample;

import hudson.Extension;
import hudson.model.TaskListener;
import org.jenkinsci.plugins.workflow.steps.*;
import org.kohsuke.stapler.DataBoundSetter;

import java.io.Serializable;
import java.util.Set;
import org.kohsuke.stapler.DataBoundConstructor;

public class CircuitBreakerStep extends AbstractStepImpl implements Serializable {

    private int maxFailures = 3;       // default
    private int resetTimeout = 10;     // default
    private String service = "default"; // default

    // No-arg constructor
    @DataBoundConstructor
    public CircuitBreakerStep() {
        // no arguments needed, all defaults
    }

    @DataBoundSetter
    public void setMaxFailures(int maxFailures) {
        this.maxFailures = maxFailures;
    }

    public int getMaxFailures() {
        return maxFailures;
    }

    @DataBoundSetter
    public void setResetTimeout(int resetTimeout) {
        this.resetTimeout = resetTimeout;
    }

    public int getResetTimeout() {
        return resetTimeout;
    }

    @DataBoundSetter
    public void setService(String service) {
        if (service != null && !service.isEmpty()) {
            this.service = service;
        }
    }

    public String getService() {
        return service;
    }

    @Override
    public StepExecution start(StepContext context) throws Exception {
        return new CircuitBreakerExecution(this, context);
    }

    @Extension
    public static class DescriptorImpl extends StepDescriptor {

        @Override
        public String getFunctionName() {
            return "circuitBreaker";
        }

        @Override
        public String getDisplayName() {
            return "Self-Healing Circuit Breaker";
        }

        @Override
        public Set<? extends Class<?>> getRequiredContext() {
            return Set.of(TaskListener.class);
        }

        // Allows the step to be called with no arguments
        @Override
        public boolean takesImplicitBlockArgument() {
            return true;
        }
    }
}
