package com.michaelrmossman.onroad.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.michaelrmossman.onroad.data.CoordinatesEntity
import com.michaelrmossman.onroad.data.DatabaseEntity
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.data.EvsCityEntity
import com.michaelrmossman.onroad.data.EvsTownEntity
import com.michaelrmossman.onroad.data.RcaNameEntity
import com.michaelrmossman.onroad.data.RegionEntity
import com.michaelrmossman.onroad.data.SettingEntity
import com.michaelrmossman.onroad.data.SpeedNameEntity
import com.michaelrmossman.onroad.data.SpeedZoneEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CoordinatesEntity::class,
        DatabaseEntity::class,
        DataSetEntity::class,
        EvsCityEntity::class,
        EvsTownEntity::class,
        RcaNameEntity::class,
        RegionEntity::class,
        SettingEntity::class,
        SpeedNameEntity::class,
        SpeedZoneEntity::class
    ],
    exportSchema = OR_EXPORT_SCHEMA,
    version = OR_DATABASE_VERSION
)
abstract class OnRoadDatabase: RoomDatabase() {

    abstract fun cityTownDao() : CityTownDao
    abstract fun datasetDao()  : DataSetDao
    abstract fun rcaDao()      : RcaDao
    abstract fun regionDao()   : RegionDao
    abstract fun settingDao()  : SettingDao
    abstract fun speedZoneDao(): SpeedZoneDao

    companion object {
        @Volatile
        private var instance: OnRoadDatabase? = null

        fun getDatabase(context: Context): OnRoadDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    OnRoadDatabase::class.java,
                    DATABASE_FILE_NAME
                )
                .createFromAsset(DATABASE_IMPORT_NAME)
                //.fallbackToDestructiveMigration() // TODO
                .build()
                .also { instance = it}
            }
        }
    }
}