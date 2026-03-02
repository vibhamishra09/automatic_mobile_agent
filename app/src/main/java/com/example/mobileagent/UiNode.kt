package com.example.mobileagent

data class UiNode(
    val tag: String,
    val text: String?,
    val contentDesc: String?,
    val viewId: String?,
    val clickable: Boolean,
    val children: MutableList<UiNode> = mutableListOf()
)