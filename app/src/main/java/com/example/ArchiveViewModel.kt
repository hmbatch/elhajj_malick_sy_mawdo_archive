package com.example

import android.app.Application
import android.content.Context
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiState {
    object Idle : AiState
    object Loading : AiState
    data class Success(val response: ArchiveResponse) : AiState
    data class Error(val message: String) : AiState
}

sealed interface AuthResult {
    object Success : AuthResult
    data class Error(val message: String) : AuthResult
}

class ArchiveViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ArchiveDatabase.getDatabase(application)
    private val repository = ArchiveRepository(database.dao())
    private val sharedPrefs = application.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    // --- Authentication States ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed a test account for Google Play reviewers
            try {
                val testEmail = "playtest@example.com"
                val existingTestUser = repository.getUserByEmail(testEmail)
                if (existingTestUser == null) {
                    val testPassword = "password123"
                    val salt = SecurityUtils.generateSalt()
                    val hash = SecurityUtils.hashPassword(testPassword, salt)
                    val testUser = User(email = testEmail, passwordHash = hash, salt = salt)
                    repository.registerUser(testUser)
                }
            } catch (e: Exception) {
                // Ignore seeding errors
            }

            val savedEmail = sharedPrefs.getString("logged_in_email", null)
            if (savedEmail != null) {
                val user = repository.getUserByEmail(savedEmail)
                _currentUser.value = user
            }
        }
    }

    fun register(email: String, password: String, onResult: (AuthResult) -> Unit) {
        val trimmedEmail = email.trim().lowercase()
        if (trimmedEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            onResult(AuthResult.Error("Please enter a valid email address."))
            return
        }
        if (password.length < 6) {
            onResult(AuthResult.Error("Password must be at least 6 characters long."))
            return
        }

        viewModelScope.launch {
            try {
                val existing = repository.getUserByEmail(trimmedEmail)
                if (existing != null) {
                    onResult(AuthResult.Error("Email is already registered."))
                    return@launch
                }

                val salt = SecurityUtils.generateSalt()
                val hash = SecurityUtils.hashPassword(password, salt)
                val newUser = User(email = trimmedEmail, passwordHash = hash, salt = salt)

                repository.registerUser(newUser)
                _currentUser.value = newUser
                sharedPrefs.edit().putString("logged_in_email", newUser.email).apply()
                onResult(AuthResult.Success)
            } catch (e: Exception) {
                onResult(AuthResult.Error(e.message ?: "Registration failed."))
            }
        }
    }

    fun login(email: String, password: String, onResult: (AuthResult) -> Unit) {
        val trimmedEmail = email.trim().lowercase()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            onResult(AuthResult.Error("Email and password fields cannot be empty."))
            return
        }

        viewModelScope.launch {
            try {
                val user = repository.getUserByEmail(trimmedEmail)
                if (user == null) {
                    onResult(AuthResult.Error("Account does not exist. Please sign up."))
                    return@launch
                }

                val computedHash = SecurityUtils.hashPassword(password, user.salt)
                if (computedHash == user.passwordHash) {
                    _currentUser.value = user
                    sharedPrefs.edit().putString("logged_in_email", user.email).apply()
                    onResult(AuthResult.Success)
                } else {
                    onResult(AuthResult.Error("Incorrect password. Please try again."))
                }
            } catch (e: Exception) {
                onResult(AuthResult.Error(e.message ?: "Login failed."))
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        sharedPrefs.edit().remove("logged_in_email").apply()
    }

    // --- State Observables ---
    val bookmarks: StateFlow<List<BookmarkedVerse>> = repository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<PracticeSession>> = repository.sessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active States ---
    private val _selectedWork = MutableStateFlow<Work>(CorpusData.works.first())
    val selectedWork: StateFlow<Work> = _selectedWork.asStateFlow()

    private val _activeVerseIndex = MutableStateFlow<Int?>(null)
    val activeVerseIndex: StateFlow<Int?> = _activeVerseIndex.asStateFlow()

    private val _isMeditationMode = MutableStateFlow(false)
    val isMeditationMode: StateFlow<Boolean> = _isMeditationMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // --- Playback / Audio Simulation ---
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _memorizationLoopLimit = MutableStateFlow(3) // Default repeat count
    val memorizationLoopLimit: StateFlow<Int> = _memorizationLoopLimit.asStateFlow()

    private val _currentLoopCount = MutableStateFlow(0)
    val currentLoopCount: StateFlow<Int> = _currentLoopCount.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f) // Simulated audio waveform height/position
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    // --- EHMS AI Engine Integration ---
    private val _aiState = MutableStateFlow<AiState>(AiState.Idle)
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    private val _customApiKey = MutableStateFlow("")
    val customApiKey: StateFlow<String> = _customApiKey.asStateFlow()

    private var playbackJob: Job? = null

    // --- Actions ---

    fun selectWork(work: Work) {
        stopPlayback()
        _selectedWork.value = work
        _activeVerseIndex.value = if (work.verses.isNotEmpty()) work.verses.first().verseIndex else null
    }

    fun selectVerse(verseIndex: Int) {
        _activeVerseIndex.value = verseIndex
        _currentLoopCount.value = 0
    }

    fun selectPreviousVerse() {
        val verses = _selectedWork.value.verses
        if (verses.isEmpty()) return
        val currentIndex = _activeVerseIndex.value ?: verses.first().verseIndex
        val pos = verses.indexOfFirst { it.verseIndex == currentIndex }
        if (pos > 0) {
            _activeVerseIndex.value = verses[pos - 1].verseIndex
            _currentLoopCount.value = 0
        }
    }

    fun selectNextVerse() {
        val verses = _selectedWork.value.verses
        if (verses.isEmpty()) return
        val currentIndex = _activeVerseIndex.value ?: verses.first().verseIndex
        val pos = verses.indexOfFirst { it.verseIndex == currentIndex }
        if (pos >= 0 && pos < verses.size - 1) {
            _activeVerseIndex.value = verses[pos + 1].verseIndex
            _currentLoopCount.value = 0
        }
    }

    fun toggleMeditationMode() {
        _isMeditationMode.value = !_isMeditationMode.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateLoopLimit(limit: Int) {
        _memorizationLoopLimit.value = limit.coerceIn(1, 5)
    }

    fun updateCustomApiKey(key: String) {
        _customApiKey.value = key
    }

    // --- Playback Control ---

    fun togglePlayback() {
        if (_isPlaying.value) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        val verses = _selectedWork.value.verses
        if (verses.isEmpty()) return

        _isPlaying.value = true
        if (_activeVerseIndex.value == null) {
            _activeVerseIndex.value = verses.first().verseIndex
        }
        _currentLoopCount.value = 1

        playbackJob = viewModelScope.launch {
            while (_isPlaying.value) {
                val currentIndex = _activeVerseIndex.value ?: verses.first().verseIndex
                val currentVerse = verses.find { it.verseIndex == currentIndex } ?: verses.first()

                // Simulate reading/chanting one loop of the active verse
                val totalLoopsNeeded = _memorizationLoopLimit.value
                
                for (progressTick in 1..20) {
                    _playbackProgress.value = progressTick / 20f
                    delay(200) // Each loop takes ~4 seconds to read/chant
                }

                if (_currentLoopCount.value < totalLoopsNeeded) {
                    // Loop the same verse
                    _currentLoopCount.value++
                } else {
                    // Save practice session log to Room
                    repository.savePracticeSession(
                        workIndex = _selectedWork.value.index,
                        verseIndex = currentVerse.verseIndex,
                        loops = _currentLoopCount.value
                    )

                    // Advance to next verse
                    val nextPos = verses.indexOf(currentVerse) + 1
                    if (nextPos < verses.size) {
                        _activeVerseIndex.value = verses[nextPos].verseIndex
                        _currentLoopCount.value = 1
                    } else {
                        // End of work reached
                        stopPlayback()
                        break
                    }
                }
            }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        _isPlaying.value = false
        _currentLoopCount.value = 0
        _playbackProgress.value = 0f
    }

    // --- Room Bookmarks Actions ---

    fun toggleBookmark(workIndex: Int, verseIndex: Int, defaultNotes: String = "") {
        viewModelScope.launch {
            val isBookmarked = isVerseBookmarked(workIndex, verseIndex)
            if (isBookmarked) {
                repository.removeBookmark(workIndex, verseIndex)
            } else {
                repository.addBookmark(workIndex, verseIndex, defaultNotes)
            }
        }
    }

    fun saveBookmarkNotes(workIndex: Int, verseIndex: Int, notes: String) {
        viewModelScope.launch {
            repository.addBookmark(workIndex, verseIndex, notes)
        }
    }

    fun isVerseBookmarked(workIndex: Int, verseIndex: Int): Boolean {
        return bookmarks.value.any { it.workIndex == workIndex && it.verseIndex == verseIndex }
    }

    fun getBookmarkNotes(workIndex: Int, verseIndex: Int): String {
        return bookmarks.value.find { it.workIndex == workIndex && it.verseIndex == verseIndex }?.userNotes ?: ""
    }

    // --- AI Engine Query Action ---

    fun queryAiEngine(promptText: String) {
        if (promptText.isBlank()) return
        _aiState.value = AiState.Loading

        viewModelScope.launch {
            val key = _customApiKey.value.trim().ifEmpty { null }
            val result = GeminiService.queryArchiveEngine(promptText, key)
            if (result != null) {
                _aiState.value = AiState.Success(result)
                
                // Automatically append newly parsed verses to our active work representation!
                // This simulates real-time parsing of El Hajj Malick Sy works.
                if (result.segmentedText.isNotEmpty()) {
                    val incomingWork = Work(
                        index = result.workMetadata.canonicalIndexNumber,
                        titleArabic = result.workMetadata.titleArabic,
                        titleTransliteration = result.workMetadata.titleTransliteration,
                        theologicalCategory = result.workMetadata.theologicalCategory,
                        description = "Analysis and parsed stanzas generated by the EHMS-Engine.",
                        verses = result.segmentedText.map { v ->
                            Verse(
                                verseIndex = v.verseIndex,
                                arabicText = v.arabicText,
                                latinTransliteration = v.latinTransliteration,
                                englishTranslation = v.englishTranslation,
                                wolofTranslationStandard = v.wolofTranslationStandard,
                                wolofalAjamiScript = v.wolofalAjamiScript ?: "",
                                memorizationLoopCount = v.memorizationLoopCount ?: 1,
                                suggestedTasbihTarget = v.suggestedTasbihTarget ?: 11
                            )
                        },
                        oralTradition = OralTraditionMetadata(
                            chantedStyleReference = result.oralTraditionMetadata?.chantedStyleReference ?: "Custom Recitation",
                            singingMelodyAirDescription = result.oralTraditionMetadata?.singingMelodyAirDescription ?: "Spoken scholarly analysis",
                            historicalContextNotes = result.oralTraditionMetadata?.historicalContextNotes ?: "Context provided by AI Engine"
                        )
                    )
                    
                    // Set as active work
                    _selectedWork.value = incomingWork
                    _activeVerseIndex.value = incomingWork.verses.firstOrNull()?.verseIndex
                }
            } else {
                _aiState.value = AiState.Error(
                    "Error querying EHMS-Engine. Please make sure a valid Google AI Studio GEMINI_API_KEY is configured."
                )
            }
        }
    }

    fun clearAiState() {
        _aiState.value = AiState.Idle
    }
}
