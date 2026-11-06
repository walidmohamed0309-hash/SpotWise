package com.example.spotwise.data

import com.example.spotwise.BuildConfig

object GeoapifyConfig {
    val API_KEY: String
        get() = BuildConfig.GEOAPIFY_API_KEY
}