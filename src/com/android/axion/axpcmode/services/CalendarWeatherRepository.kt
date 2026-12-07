/*
 * Copyright (C) 2025-2026 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.axion.axpcmode.services

import android.content.Context
import android.database.ContentObserver
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import android.util.Log
import androidx.core.graphics.drawable.toBitmap
import org.omnirom.omnijaws.client.OmniJawsClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class WeatherData(
    val temp: String,
    val tempUnit: String?,
    val condition: String,
    val city: String?,
)

data class CalendarEvent(
    val title: String,
    val startMs: Long,
    val endMs: Long,
    val allDay: Boolean,
    val color: Int,
)

class CalendarWeatherRepository(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handler = Handler(Looper.getMainLooper())

    private val _weather = MutableStateFlow<WeatherData?>(null)
    val weather: StateFlow<WeatherData?> = _weather.asStateFlow()

    private val _weatherIcon = MutableStateFlow<Bitmap?>(null)
    val weatherIcon: StateFlow<Bitmap?> = _weatherIcon.asStateFlow()

    private val _todayEvents = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val todayEvents: StateFlow<List<CalendarEvent>> = _todayEvents.asStateFlow()

    private val weatherClient = OmniJawsClient.get()
    private var calendarObserver: ContentObserver? = null

    private val weatherObserver = object : OmniJawsClient.OmniJawsObserver {
        override fun weatherUpdated() {
            scope.launch { refreshWeather() }
        }

        override fun weatherError(errorReason: Int) {
            Log.w(TAG, "OmniJaws error $errorReason")
        }
    }

    fun start() {
        weatherClient.addObserver(context, weatherObserver)
        scope.launch { refreshWeather() }
        scope.launch { refreshTodayEvents() }

        calendarObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                scope.launch { refreshTodayEvents() }
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                CalendarContract.Events.CONTENT_URI, true, calendarObserver!!
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to register calendar observer", e)
        }
    }

    fun stop() {
        weatherClient.removeObserver(context, weatherObserver)
        calendarObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
            calendarObserver = null
        }
        handler.removeCallbacksAndMessages(null)
    }

    private fun refreshWeather() {
        if (!weatherClient.isOmniJawsEnabled(context)) {
            _weather.value = null
            _weatherIcon.value = null
            return
        }
        weatherClient.queryWeather(context)
        val info = weatherClient.weatherInfo
        val temp = info?.temp
        if (info == null || temp == null) {
            _weather.value = null
            _weatherIcon.value = null
            return
        }
        _weather.value = WeatherData(
            temp = temp,
            tempUnit = info.tempUnits,
            condition = info.condition.orEmpty(),
            city = info.city,
        )
        _weatherIcon.value = runCatching {
            weatherClient.getWeatherConditionImage(context, info.conditionCode)
                .toBitmap(ICON_SIZE_PX, ICON_SIZE_PX)
        }.getOrNull()
    }

    private fun refreshTodayEvents() {
        try {
            val now = Calendar.getInstance()
            val startOfDay = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endOfDay = startOfDay + DAY_MS - 1

            val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
                .appendPath(startOfDay.toString())
                .appendPath(endOfDay.toString())
                .build()

            val projection = arrayOf(
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.CALENDAR_COLOR,
            )

            val events = mutableListOf<CalendarEvent>()
            context.contentResolver.query(
                uri, projection, null, null, CalendarContract.Instances.BEGIN
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    events.add(
                        CalendarEvent(
                            title = cursor.getString(0) ?: "",
                            startMs = cursor.getLong(1),
                            endMs = cursor.getLong(2),
                            allDay = cursor.getInt(3) != 0,
                            color = cursor.getInt(4),
                        )
                    )
                }
            }
            _todayEvents.value = events
        } catch (e: Exception) {
            Log.w(TAG, "Calendar query failed", e)
            _todayEvents.value = emptyList()
        }
    }

    companion object {
        private const val TAG = "CalendarWeatherRepo"
        // Drawn at 32dp; enough for xxxhdpi.
        private const val ICON_SIZE_PX = 128
        private const val DAY_MS = 24 * 60 * 60 * 1000L
    }
}
