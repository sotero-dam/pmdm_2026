package com.example.simonadice.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.simonadice.data.AppDatabase
import com.example.simonadice.data.RoomRecordRepository
import com.example.simonadice.viewmodel.SimonViewModel

class MainActivity : ComponentActivity() {

    private val viewModelFactory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SimonViewModel::class.java)) {
                // Inicializamos Room de xeito básico
                val db = Room.databaseBuilder(
                    applicationContext,
                    AppDatabase::class.java, "simon_room_db"
                ).build()

                val repository = RoomRecordRepository(db.recordDao())
                @Suppress("UNCHECKED_CAST")
                return SimonViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    private val viewModel: SimonViewModel by viewModels { viewModelFactory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SimonGameScreen(viewModel)
            }
        }
    }
}