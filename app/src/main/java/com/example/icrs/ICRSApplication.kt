package com.example.icrs

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for ICRS.
 *
 * The [@HiltAndroidApp] annotation triggers Hilt's code generation and sets up
 * the dependency injection component hierarchy for the entire app.
 */
@HiltAndroidApp
class ICRSApplication : Application()
