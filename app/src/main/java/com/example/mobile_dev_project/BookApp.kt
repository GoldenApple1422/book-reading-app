package com.example.mobile_dev_project

import android.app.Application
import com.example.mobile_dev_project.data.FileRepository

// Application container class used for manual DI
class AppContainer(app: Application) {
    val fileRepository = FileRepository(app.applicationContext)
}

class BookApp : Application() {

    // Application container
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
