package com.example.simonadice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simonadice.data.RecordRepository
import com.example.simonadice.model.GameConfig
import com.example.simonadice.model.GameState
import com.example.simonadice.model.Record
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import kotlin.random.Random

class SimonViewModel(private val recordRepository: RecordRepository? = null) : ViewModel() {

    private val repo: RecordRepository
        get() = recordRepository ?: object : RecordRepository {
            override suspend fun getRecord(): Record = Record()
            override suspend fun saveRecord(record: Record) {}
        }

    private val _gameState = MutableStateFlow(GameState.IDLE)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _level = MutableStateFlow(0)
    val level: StateFlow<Int> = _level.asStateFlow()

    private val _litButtonId = MutableStateFlow<Int?>(null)
    val litButtonId: StateFlow<Int?> = _litButtonId.asStateFlow()

    private val _message = MutableStateFlow("LISTO")
    val message: StateFlow<String> = _message.asStateFlow()

    private val _currentRecord = MutableStateFlow(Record())
    val currentRecord: StateFlow<Record> = _currentRecord.asStateFlow()

    private val sequence = mutableListOf<Int>()
    private var playerStep = 0

    init {
        loadRecord()
    }

    private fun loadRecord() {
        viewModelScope.launch {
            _currentRecord.value = repo.getRecord()
            if (_gameState.value == GameState.IDLE) {
                updateStartMessage()
            }
        }
    }

    fun startGame() {
        if (_gameState.value == GameState.SIMON) return
        sequence.clear()
        playerStep = 0
        _level.value = 0
        _message.value = "MEMORIZA"
        addToSequence()
        playSequence()
    }

    private fun addToSequence() {
        sequence.add(Random.nextInt(GameConfig.COLORS.size))
    }

    private fun playSequence() {
        _gameState.value = GameState.SIMON
        viewModelScope.launch {
            delay(500)
            for (colorId in sequence) {
                flashButton(colorId)
                delay(GameConfig.DELAY_BETWEEN_MS)
            }
            _gameState.value = GameState.PLAYER
            _message.value = "TU TURNO"
        }
    }

    private suspend fun flashButton(colorId: Int) {
        _litButtonId.value = colorId
        delay(GameConfig.DURATION_LIGHT_MS)
        _litButtonId.value = null
    }

    fun handlePlayerInput(colorId: Int) {
        if (_gameState.value != GameState.PLAYER) return

        viewModelScope.launch {
            flashButton(colorId)
            if (colorId == sequence[playerStep]) {
                playerStep++
                if (playerStep == sequence.size) {
                    _level.value++
                    _gameState.value = GameState.IDLE
                    _message.value = "BIEN"
                    delay(800)
                    nextRound()
                }
            } else {
                _gameState.value = GameState.GAMEOVER
                val finalScore = _level.value
                _message.value = "FIN - PUNTOS: $finalScore"
                checkForNewRecord(finalScore)
            }
        }
    }

    private fun nextRound() {
        playerStep = 0
        addToSequence()
        playSequence()
    }

    private fun checkForNewRecord(maxRonda: Int) {
        if (maxRonda > _currentRecord.value.highScore) {
            val newRecord = Record(maxRonda, Date())
            viewModelScope.launch {
                repo.saveRecord(newRecord)
                _currentRecord.value = newRecord
                _message.value += "\nNUEVO RECORD"
            }
        }
    }

    private fun updateStartMessage() {
        val record = _currentRecord.value
        _message.value = if (record.highScore > 0) "RECORD: ${record.highScore}" else "PULSA START"
    }
}