package io.jenkins.plugins.sample;

import hudson.Extension;
import hudson.model.TaskListener;
import org.jenkinsci.plugins.workflow.steps.*;

import java.io.Serializable;
import java.util.Set;
import org.kohsuke.stapler.DataBoundConstructor;

public class CompensatingTransactionStep extends AbstractStepImpl implements Serializable {

    private String name;

    public CompensatingTransactionStep() {}

    @DataBoundConstructor
    public CompensatingTransactionStep(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public StepExecution start(StepContext context) throws Exception {
        return new CompensatingTransactionExecution(this, context);
    }

    @Extension
    public static class DescriptorImpl extends StepDescriptor {

        @Override
        public String getFunctionName() {
            return "compensatingTransaction";
        }

        @Override
        public String getDisplayName() {
            return "Compensating Transaction Step";
        }

        @Override
        public Set<? extends Class<?>> getRequiredContext() {
            return Set.of(TaskListener.class);
        }

        @Override
        public boolean takesImplicitBlockArgument() {
            return true; // <-- this allows pipeline { ... } body
        }
    }
}
