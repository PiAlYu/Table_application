package com.example.tableapplication.data.preferences

data class UserSettings(
    val serverUrl: String,
    val readKey: String,
    val writeKey: String,
    val selectedGroup: String
)
