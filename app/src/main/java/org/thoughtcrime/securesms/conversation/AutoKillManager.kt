package org.thoughtcrime.securesms.conversation

import android.os.Handler
import android.os.Looper
import org.thoughtcrime.securesms.database.model.MessageId
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages auto-kill functionality for messages
 */
object AutoKillManager {
    private val handler = Handler(Looper.getMainLooper())
    private val autoKillStates = ConcurrentHashMap<Long, Int>() // threadId -> seconds
    private val pendingKills = ConcurrentHashMap<MessageId, Runnable>()
    
    fun setAutoKill(threadId: Long, seconds: Int) {
        if (seconds <= 0 || seconds > 10800) { // 3 hour limit
            autoKillStates.remove(threadId)
        } else {
            autoKillStates[threadId] = seconds
        }
    }
    
    fun getAutoKillSeconds(threadId: Long): Int? = autoKillStates[threadId]
    
    fun scheduleAutoKill(messageId: MessageId, threadId: Long) {
        val seconds = autoKillStates[threadId] ?: return
        
        val killTask = Runnable {
            MessageUnsendUtil.unsendMessage(messageId)
            pendingKills.remove(messageId)
        }
        
        pendingKills[messageId] = killTask
        handler.postDelayed(killTask, seconds * 1000L)
    }
    
    fun cancelAutoKill(messageId: MessageId) {
        pendingKills.remove(messageId)?.let { handler.removeCallbacks(it) }
    }
}
