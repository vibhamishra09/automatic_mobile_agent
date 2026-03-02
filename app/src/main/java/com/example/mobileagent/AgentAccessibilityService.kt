package com.example.mobileagent

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

import kotlinx.coroutines.*

import com.example.mobileagent.memory.*
import com.example.mobileagent.planner.UtgPlanner

class AgentAccessibilityService : AccessibilityService() {

    private lateinit var db: MemoryDatabase
    private lateinit var screenDao: ScreenDao
    private lateinit var transitionDao: TransitionDao
    private lateinit var planner: UtgPlanner

    private var lastScreenHash: String? = null
    private var previousScreenHash: String? = null
    private var lastActionDescription: String? = null

    private var autoNavigationTarget: String? = null
    private var isExecuting = false

    override fun onServiceConnected() {
        super.onServiceConnected()

        db = MemoryDatabase.getDatabase(applicationContext)
        screenDao = db.screenDao()
        transitionDao = db.transitionDao()
        planner = UtgPlanner(transitionDao)

        Log.d("AGENT_DEBUG", "Accessibility Service Connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (event == null) return

        val root = rootInActiveWindow ?: return
        val packageName = root.packageName?.toString() ?: "unknown"

        // Capture click description
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_CLICKED) {
            lastActionDescription =
                event.text?.joinToString(" ")
                    ?: event.contentDescription?.toString()
                            ?: "unknown_click"
        }

        val parsedTree = GuiParser.parse(root)
        val html = GuiParser.toHtml(parsedTree)
        val screenHash = GuiParser.generateHash(html)

        Log.d("AGENT_SCREEN", screenHash)

        if (screenHash != lastScreenHash) {

            val screenEntity = ScreenEntity(
                screenHash = screenHash,
                packageName = packageName,
                html = html,
                timestamp = System.currentTimeMillis()
            )

            CoroutineScope(Dispatchers.IO).launch {

                screenDao.insertScreen(screenEntity)

                if (previousScreenHash != null && lastActionDescription != null) {

                    val transition = TransitionEntity(
                        fromScreenHash = previousScreenHash!!,
                        toScreenHash = screenHash,
                        action = lastActionDescription!!,
                        packageName = packageName,
                        timestamp = System.currentTimeMillis()
                    )

                    transitionDao.insertTransition(transition)

                    Log.d("AGENT_UTG", "Transition stored")
                }
            }

            previousScreenHash = screenHash
            lastScreenHash = screenHash
        }

        // Trigger navigation only once manually for testing
        if (autoNavigationTarget != null && !isExecuting) {

            isExecuting = true

            CoroutineScope(Dispatchers.IO).launch {

                val path = planner.findPath(screenHash, autoNavigationTarget!!)

                if (path != null && path.isNotEmpty()) {

                    Log.d("AGENT_AUTO", "Path found, executing")

                    withContext(Dispatchers.Main) {
                        executePath(path)
                    }

                } else {
                    Log.d("AGENT_AUTO", "No path found")
                }

                isExecuting = false
                autoNavigationTarget = null
            }
        }
    }

    override fun onInterrupt() {
        Log.d("AGENT_DEBUG", "Accessibility Interrupted")
    }

    // ===============================
    // MANUAL TRIGGER (call from debug)
    // ===============================

    fun startAutoNavigation(targetHash: String) {
        autoNavigationTarget = targetHash
        Log.d("AGENT_AUTO", "Auto navigation requested")
    }

    // ===============================
    // EXECUTOR
    // ===============================

    private fun clickByText(root: AccessibilityNodeInfo, text: String): Boolean {

        val nodes = root.findAccessibilityNodeInfosByText(text)

        if (!nodes.isNullOrEmpty()) {
            for (node in nodes) {
                if (node.isClickable) {
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    Log.d("AGENT_EXECUTOR", "Clicked: $text")
                    return true
                }
            }
        }
        return false
    }

    private suspend fun executePath(path: List<TransitionEntity>) {

        for (transition in path) {

            val root = rootInActiveWindow ?: return

            clickByText(root, transition.action)

            delay(1000)
        }
    }
}