package io.jenkins.plugins.sample;

import hudson.Extension;
import hudson.model.TaskListener;
import org.jenkinsci.plugins.workflow.steps.*;
import org.kohsuke.stapler.DataBoundConstructor;
import org.kohsuke.stapler.DataBoundSetter;

import java.io.Serializable;
import java.util.Set;

public class DeadLetterChannelStep extends AbstractStepImpl implements Serializable {

    private String channelName = "default";

    @DataBoundConstructor
    public DeadLetterChannelStep() {
        // no args needed
    }

    @DataBoundSetter
    public void setChannelName(String channelName) {
        if (channelName != null && !channelName.isEmpty()) {
            this.channelName = channelName;
        }
    }

    public String getChannelName() {
        return channelName;
    }

    @Override
    public StepExecution start(StepContext context) throws Exception {
        return new DeadLetterChannelExecution(this, context);
    }

    @Extension
    public static class DescriptorImpl extends StepDescriptor {
        @Override
        public String getFunctionName() {
            return "deadLetterChannel";
        }

        @Override
        public String getDisplayName() {
            return "Dead Letter Channel (capture failed blocks)";
        }

        @Override
        public Set<? extends Class<?>> getRequiredContext() {
            return Set.of(TaskListener.class);
        }

        @Override
        public boolean takesImplicitBlockArgument() {
            return true;
        }
    }
}
