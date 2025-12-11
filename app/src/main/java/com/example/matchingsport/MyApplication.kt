package com.example.matchingsport

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Custom Application class for initializing Hilt dependency injection
 * and other application-wide configurations.
 */
@HiltAndroidApp
class MyApplication : Application()

