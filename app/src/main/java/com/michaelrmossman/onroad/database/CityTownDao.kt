package com.michaelrmossman.onroad.database

import androidx.room.Dao
import androidx.room.Query
import com.michaelrmossman.onroad.data.EvsCityEntity

@Dao
interface CityTownDao {

    @Query("SELECT * FROM $TABLE_NAME_EVS_CITY")
    suspend fun getAllCities(): List<EvsCityEntity>

    @Query("""
        SELECT $COLUMN_NAME_EVS_CITY FROM $TABLE_NAME_EVS_CITY
    """)
    suspend fun getAllCityNames(): List<String>

    @Query("""
        SELECT $COLUMN_NAME_EVS_CITY FROM $TABLE_NAME_EVS_CITY
        WHERE $COLUMN_NAME_ITEM_ID = :id
    """)
    suspend fun getCityNamesByItemId(id: Int): List<String>

    @Query("""
        SELECT $COLUMN_NAME_EVS_TOWN FROM $TABLE_NAME_EVS_TOWN
        WHERE $COLUMN_NAME_EVS_CITY = :city
    """)
    suspend fun getTownsByCity(city: String): List<String>
}