package com.example.callblock

data class BlockedNumbers(
    val number: String,
    val blockIncoming: Boolean = false,
    val blockOutgoing: Boolean = false
)
