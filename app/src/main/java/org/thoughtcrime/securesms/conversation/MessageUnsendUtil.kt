package org.thoughtcrime.securesms.conversation

import org.thoughtcrime.securesms.database.SignalDatabase
import org.thoughtcrime.securesms.database.model.MessageId
import org.thoughtcrime.securesms.database.model.MessageRecord
import org.thoughtcrime.securesms.sms.MessageSender
import org.thoughtcrime.securesms.util.MessageConstraintsUtil

/**
 * Utility for unsending messages
 */
object MessageUnsendUtil {

  /**
   * Unsend all messages in a thread that can be unsent.
   */
  fun unsendAllMessages(threadId: Long) {
    val messages = SignalDatabase.messages.getMessagesInThreadAfterInclusive(threadId, 0, 1000)
    for (message in messages) {
      if (canUnsend(message)) {
        try {
          MessageSender.sendRemoteDelete(message.id)
        } catch (e: Exception) {
          // Log error appropriately
        }
      }
    }
  }

  /**
   * Unsend a single message by ID
   */
  fun unsendMessage(messageId: MessageId) {
    try {
      val message = SignalDatabase.messages.getMessageRecord(messageId.id)
      if (message != null && canUnsend(message)) {
        MessageSender.sendRemoteDelete(message.id)
      }
    } catch (e: Exception) {
      // Log error
    }
  }

  /**
   * Check if a message can be unsent
   */
  private fun canUnsend(message: MessageRecord): Boolean {
    return MessageConstraintsUtil.isValidRemoteDeleteSend(message, System.currentTimeMillis())
  }
}