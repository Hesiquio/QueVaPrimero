package com.quevaprimero.app

import android.app.Application
import com.quevaprimero.app.audio.AmbientMusicManager
import com.quevaprimero.app.data.backup.ExportBackupManager
import com.quevaprimero.app.data.db.AppDatabase
import com.quevaprimero.app.data.packs.StudyPackManager
import com.quevaprimero.app.data.prefs.UserPreferencesRepository
import com.quevaprimero.app.data.repository.QueVaPrimeroRepository
import com.quevaprimero.app.notifications.ReminderWorker
import com.quevaprimero.app.tts.BibleTtsController

class QueVaPrimeroApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var prefsRepository: UserPreferencesRepository
        private set
    lateinit var packManager: StudyPackManager
        private set
    lateinit var repository: QueVaPrimeroRepository
        private set
    lateinit var backupManager: ExportBackupManager
        private set
    lateinit var ttsController: BibleTtsController
        private set
    lateinit var ambientMusic: AmbientMusicManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        prefsRepository = UserPreferencesRepository(this)
        packManager = StudyPackManager(this)
        repository = QueVaPrimeroRepository(this, database, prefsRepository)
        backupManager = ExportBackupManager(this, database, prefsRepository)
        ttsController = BibleTtsController(this)
        ambientMusic = AmbientMusicManager(this)
        ReminderWorker.ensureNotificationChannel(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        ttsController.shutdown()
        ambientMusic.shutdown()
    }
}
