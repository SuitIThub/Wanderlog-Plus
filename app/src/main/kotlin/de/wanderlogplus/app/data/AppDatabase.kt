package de.wanderlogplus.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FieldEntity::class, OutboxEntity::class, PendingUploadEntity::class], version = 6, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): FieldDao
    abstract fun pendingUploads(): PendingUploadDao
}
