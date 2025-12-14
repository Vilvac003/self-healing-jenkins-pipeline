package io.jenkins.plugins.sample;

import hudson.Extension;
import hudson.model.TaskListener;
import org.jenkinsci.plugins.workflow.steps.*;

import org.kohsuke.stapler.DataBoundConstructor;
import java.util.Set;
import java.util.Collections;
import java.io.Serializable;

public class RetryStep extends Step implements Serializable {
    private final int max;
    private final int delay;

    @DataBoundConstructor
    public RetryStep(int max, int delay) {
        this.max = max;
        this.delay = delay;
    }

    public int getMax() { return max; }
    public int getDelay() { return delay; }

    @Override
    public StepExecution start(StepContext context) throws Exception {
        return new RetryStepExecution(this, context);
    }

    @Extension
    public static class DescriptorImpl extends StepDescriptor {
        @Override
        public String getFunctionName() {
            return "retryStep";
        }

        @Override
        public String getDisplayName() {
            return "SelfHeal Retry Step";
        }

        @Override
        public Set<Class<?>> getRequiredContext() {
            // Must include BodyExecution if the step can accept a closure
            return Set.of(TaskListener.class); // only what you actually need
        }

        @Override
        public boolean takesImplicitBlockArgument() {
            return true; // important! allows { ... } closure syntax
        }
    }
}
