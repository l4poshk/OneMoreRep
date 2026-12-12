package com.onemorerep

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Entry point for Hilt: it builds the dependency graph when the app starts.
@HiltAndroidApp
class OneMoreRepApp : Application()
