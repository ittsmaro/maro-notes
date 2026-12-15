package maro.notes

import android.app.Application
import maro.notes.data.Graph

class MaroNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
    }
}
