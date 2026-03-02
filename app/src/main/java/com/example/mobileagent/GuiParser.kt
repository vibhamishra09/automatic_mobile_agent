package com.example.mobileagent

import android.view.accessibility.AccessibilityNodeInfo
import java.security.MessageDigest

object GuiParser {

    // Entry point
    fun parse(root: AccessibilityNodeInfo?): UiNode? {
        if (root == null) return null
        return buildTree(root)
    }

    // Build structured tree
    private fun buildTree(node: AccessibilityNodeInfo?): UiNode? {
        if (node == null) return null

        // Prune invisible
        if (!node.isVisibleToUser) return null

        val tag = mapClassToTag(node.className?.toString())

        val uiNode = UiNode(
            tag = tag,
            text = node.text?.toString(),
            contentDesc = node.contentDescription?.toString(),
            viewId = node.viewIdResourceName,
            clickable = node.isClickable
        )

        for (i in 0 until node.childCount) {
            val child = buildTree(node.getChild(i))
            if (child != null) {
                uiNode.children.add(child)
            }
        }

        // Remove useless container nodes
        if (uiNode.children.isEmpty()
            && uiNode.text.isNullOrBlank()
            && !uiNode.clickable
        ) {
            return null
        }

        return uiNode
    }

    // Map Android classes to HTML-like tags
    private fun mapClassToTag(className: String?): String {
        if (className == null) return "div"

        return when {
            className.contains("Button") -> "button"
            className.contains("EditText") -> "input"
            className.contains("TextView") -> "p"
            className.contains("ImageView") -> "img"
            className.contains("RecyclerView") -> "list"
            else -> "div"
        }
    }

    // Convert tree to simplified HTML string
    fun toHtml(node: UiNode?, depth: Int = 0): String {
        if (node == null) return ""

        val indent = "  ".repeat(depth)
        val builder = StringBuilder()

        val textContent = listOfNotNull(node.text, node.contentDesc)
            .joinToString(" ")
            .trim()

        builder.append("$indent<${node.tag}")

        if (!node.viewId.isNullOrBlank())
            builder.append(" id=\"${node.viewId}\"")

        if (node.clickable)
            builder.append(" clickable=\"true\"")

        builder.append(">")

        if (textContent.isNotBlank())
            builder.append(textContent)

        builder.append("</${node.tag}>\n")

        node.children.forEach {
            builder.append(toHtml(it, depth + 1))
        }

        return builder.toString()
    }

    // Generate screen hash (for UTG)
    fun generateHash(html: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(html.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}