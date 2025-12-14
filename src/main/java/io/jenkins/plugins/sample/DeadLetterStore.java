package io.jenkins.plugins.sample;

import hudson.FilePath;
import hudson.model.TaskListener;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DeadLetterStore implements Serializable {

    /**
     * Stores the failure details in a dedicated file under workspace/dead_letters/.
     */
    public static synchronized void store(String channel, Throwable t, TaskListener listener, FilePath workspace) {
        try {
            if (workspace == null) {
                listener.getLogger().println("[DLC] Warning: No workspace available, skipping file write.");
                return;
            }

            // Create folder: workspace/dead_letters/
            FilePath dlcFolder = new FilePath(workspace, "dead_letters");
            if (!dlcFolder.exists()) {
                dlcFolder.mkdirs();
            }

            // Create filename with timestamp and channel name
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String safeChannel = channel.replaceAll("[^a-zA-Z0-9_-]", "_");
            FilePath file = new FilePath(dlcFolder, safeChannel + "_" + timestamp + ".log");

            // Write failure info
            String message = "=== Dead Letter Captured ===\n"
                    + "Channel: " + channel + "\n"
                    + "Timestamp: " + timestamp + "\n"
                    + "Error: " + t.getMessage() + "\n\n"
                    + "Stacktrace:\n";

            StringBuilder stack = new StringBuilder();
            for (StackTraceElement el : t.getStackTrace()) {
                stack.append("  at ").append(el.toString()).append("\n");
            }

            file.write(message + stack, "UTF-8");

            listener.getLogger().println("[DLC] Failure stored in: " + file.getRemote());

        } catch (IOException | InterruptedException e) {
            listener.getLogger().println("[DLC] Error writing to file: " + e.getMessage());
        }
    }
}
