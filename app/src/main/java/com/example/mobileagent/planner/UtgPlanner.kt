package com.example.mobileagent.planner

import com.example.mobileagent.memory.TransitionDao
import com.example.mobileagent.memory.TransitionEntity

class UtgPlanner(
    private val transitionDao: TransitionDao
) {

    suspend fun findPath(
        startHash: String,
        goalHash: String
    ): List<TransitionEntity>? {

        val visited = mutableSetOf<String>()
        val queue: ArrayDeque<List<TransitionEntity>> = ArrayDeque()

        // Initialize queue with transitions starting from startHash
        val initialTransitions = transitionDao.getTransitionsFrom(startHash)

        for (transition in initialTransitions) {
            queue.add(listOf(transition))
        }

        while (queue.isNotEmpty()) {

            val path = queue.removeFirst()
            val lastTransition = path.last()

            val currentHash = lastTransition.toScreenHash

            if (currentHash == goalHash) {
                return path
            }

            if (!visited.contains(currentHash)) {
                visited.add(currentHash)

                val nextTransitions =
                    transitionDao.getTransitionsFrom(currentHash)

                for (next in nextTransitions) {
                    val newPath = path + next
                    queue.add(newPath)
                }
            }
        }

        return null
    }
}