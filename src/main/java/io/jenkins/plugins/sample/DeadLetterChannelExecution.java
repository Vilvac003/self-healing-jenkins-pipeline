package io.jenkins.plugins.sample;

import hudson.FilePath;
import hudson.model.TaskListener;
import org.jenkinsci.plugins.workflow.steps.*;

import java.io.Serializable;

public class DeadLetterChannelExecution extends StepExecution implements Serializable {

    private final DeadLetterChannelStep step;
    private transient TaskListener listener;

    public DeadLetterChannelExecution(DeadLetterChannelStep step, StepContext context) {
        super(context);
        this.step = step;
    }

    @Override
    public boolean start() throws Exception {
        listener = getContext().get(TaskListener.class);
        String channel = step.getChannelName();
        FilePath workspace = getContext().get(FilePath.class);

        listener.getLogger().println("[DLC] Starting Dead Letter Channel for '" + channel + "'");

        getContext().newBodyInvoker()
            .withCallback(new BodyExecutionCallback.TailCall() {
                @Override
                protected void finished(StepContext context) {
                    listener.getLogger().println("[DLC] Block completed successfully for '" + channel + "'");
                    context.onSuccess(null);
                }

                @Override
                public void onFailure(StepContext context, Throwable t) {
                    listener.getLogger().println("[DLC] Captured failure for '" + channel + "': " + t.getMessage());
                    DeadLetterStore.store(channel, t, listener, workspace);
                    context.onSuccess(null); // don't fail the pipeline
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
