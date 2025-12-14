package io.jenkins.plugins.sample;

import org.jenkinsci.plugins.workflow.steps.StepContext;
import org.jenkinsci.plugins.workflow.steps.StepExecution;
import org.jenkinsci.plugins.workflow.steps.BodyExecutionCallback;
import hudson.model.TaskListener;

import java.util.concurrent.TimeUnit;

public class RetryStepExecution extends StepExecution {
    private static final long serialVersionUID = 1L;
    private final transient RetryStep step; // make transient

    public RetryStepExecution(RetryStep step, StepContext context) {
        super(context);
        this.step = step;
    }

    @Override
    public boolean start() throws Exception {
        runAttempt(1);
        return false; // async
    }

    private void runAttempt(int attempt) throws Exception {
        // Get listener here, do NOT store it
        TaskListener listener = getContext().get(TaskListener.class);
        listener.getLogger().println("[selfheal] attempt " + attempt + "/" + step.getMax());

        getContext().newBodyInvoker()
                .withCallback(new BodyExecutionCallback() {
                    @Override
                    public void onSuccess(StepContext context, Object result) {
                        try {
                            context.get(TaskListener.class).getLogger().println("[selfheal] attempt " + attempt + " succeeded");
                            context.onSuccess(result);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }

                    @Override
                    public void onFailure(StepContext context, Throwable t) {
                        try {
                            context.get(TaskListener.class).getLogger().println("[selfheal] attempt " + attempt + " failed: " + t.getMessage());
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }

                        if (attempt < step.getMax()) {
                            try {
                                TimeUnit.SECONDS.sleep(step.getDelay());
                                runAttempt(attempt + 1);
                            } catch (Exception e) {
                                context.onFailure(e);
                            }
                        } else {
                            context.onFailure(t);
                        }
                    }
                })
                .start();
    }
}
