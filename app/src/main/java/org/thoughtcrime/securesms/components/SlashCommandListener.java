package org.thoughtcrime.securesms.components;

import org.thoughtcrime.securesms.conversation.SlashCommandProcessor;

/**
 * Interface for handling slash command events
 */
public interface SlashCommandListener {
    /**
     * Called when a slash command is detected and processed
     * @param command The command that was entered
     * @param result The intercept result from processing
     */
    void onSlashCommand(String command, SlashCommandProcessor.InterceptResult result);
}
