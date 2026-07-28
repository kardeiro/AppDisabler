package com.kardeiro.appdisabler.domain.model

data class Profile(
    val id: Long = 0,
    val name: String,
    val packageNames: List<String>
)
