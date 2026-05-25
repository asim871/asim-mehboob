package com.example.ui

import android.app.Application
import android.os.CountDownTimer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClerkUser
import com.example.data.ClerkAuthManager
import com.example.data.KbcQuestion
import com.example.data.QuestionBank
import com.example.network.GeminiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface QuestionState {
    object Idle : QuestionState
    object Loading : QuestionState
    data class Success(val question: KbcQuestion) : QuestionState
    data class Error(val message: String) : QuestionState
}

class KbcViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext

    // Screen State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Question & Game Play State
    private val _questionState = MutableStateFlow<QuestionState>(QuestionState.Idle)
    val questionState: StateFlow<QuestionState> = _questionState.asStateFlow()

    private val _currentLevel = MutableStateFlow(1)
    val currentLevel: StateFlow<Int> = _currentLevel.asStateFlow()

    // Lifeline States
    private val _lifelineFiftyFiftyUsed = MutableStateFlow(false)
    val lifelineFiftyFiftyUsed: StateFlow<Boolean> = _lifelineFiftyFiftyUsed.asStateFlow()
    private val _disabledOptions = MutableStateFlow<Set<String>>(emptySet()) // Holds option letters: "A", "B", "C", "D"
    val disabledOptions: StateFlow<Set<String>> = _disabledOptions.asStateFlow()

    private val _lifelineFlipUsed = MutableStateFlow(false)
    val lifelineFlipUsed: StateFlow<Boolean> = _lifelineFlipUsed.asStateFlow()

    private val _lifelineAudienceUsed = MutableStateFlow(false)
    val lifelineAudienceUsed: StateFlow<Boolean> = _lifelineAudienceUsed.asStateFlow()
    private val _audiencePollResult = MutableStateFlow<Map<String, Int>?>(null)
    val audiencePollResult: StateFlow<Map<String, Int>?> = _audiencePollResult.asStateFlow()

    private val _lifelinePhoneUsed = MutableStateFlow(false)
    val lifelinePhoneUsed: StateFlow<Boolean> = _lifelinePhoneUsed.asStateFlow()
    private val _phoneFriendMessage = MutableStateFlow<String?>(null)
    val phoneFriendMessage: StateFlow<String?> = _phoneFriendMessage.asStateFlow()

    // Timer State
    private val _timerRemaining = MutableStateFlow(30)
    val timerRemaining: StateFlow<Int> = _timerRemaining.asStateFlow()
    private val _timerActive = MutableStateFlow(false)
    val timerActive: StateFlow<Boolean> = _timerActive.asStateFlow()

    private var countDownTimer: CountDownTimer? = null

    // Choice / Play state
    private val _selectedAnswer = MutableStateFlow<String?>(null) // "A", "B", "C", "D"
    val selectedAnswer: StateFlow<String?> = _selectedAnswer.asStateFlow()
    private val _isAnswerChecked = MutableStateFlow(false)
    val isAnswerChecked: StateFlow<Boolean> = _isAnswerChecked.asStateFlow()

    private val _wonAmount = MutableStateFlow("Rs. 0")
    val wonAmount: StateFlow<String> = _wonAmount.asStateFlow()

    // Game Finished States
    private val _gameFinishedReason = MutableStateFlow<GameFinishReason?>(null)
    val gameFinishedReason: StateFlow<GameFinishReason?> = _gameFinishedReason.asStateFlow()

    // Clerk User Details
    val clerkUser: StateFlow<ClerkUser?> = ClerkAuthManager.currentUser

    init {
        ClerkAuthManager.initialize(context)
        // If a user was logged in previously, head to Dashboard, otherwise to Splash -> Auth
        if (clerkUser.value != null) {
            _currentScreen.value = Screen.Dashboard
        }
    }

    fun setScreen(screen: Screen) {
        _currentScreen.value = screen
    }

    fun startNewGame() {
        _currentLevel.value = 1
        _wonAmount.value = "Rs. 0"
        _lifelineFiftyFiftyUsed.value = false
        _disabledOptions.value = emptySet()
        _lifelineFlipUsed.value = false
        _lifelineAudienceUsed.value = false
        _audiencePollResult.value = null
        _lifelinePhoneUsed.value = false
        _phoneFriendMessage.value = null
        _selectedAnswer.value = null
        _isAnswerChecked.value = false
        _gameFinishedReason.value = null
        
        _currentScreen.value = Screen.Game
        loadQuestion(1)
    }

    private fun loadQuestion(level: Int) {
        cancelTimer()
        _selectedAnswer.value = null
        _isAnswerChecked.value = false
        _disabledOptions.value = emptySet()
        _audiencePollResult.value = null
        _phoneFriendMessage.value = null
        _questionState.value = QuestionState.Loading

        viewModelScope.launch {
            try {
                val question = GeminiClient.generateKbcQuestion(level)
                _questionState.value = QuestionState.Success(question)
                
                // Start KBC High-stakes ticker!
                val initialSeconds = question.timerSeconds
                if (initialSeconds > 0) {
                    _timerRemaining.value = initialSeconds
                    startTimer(initialSeconds)
                } else {
                    _timerRemaining.value = 0
                    _timerActive.value = false
                }
            } catch (e: Exception) {
                _questionState.value = QuestionState.Error("سوال حاصل کرنے میں دشواری پیش آ رہی ہے۔")
            }
        }
    }

    private fun startTimer(durationSeconds: Int) {
        cancelTimer()
        _timerActive.value = true
        countDownTimer = object : CountDownTimer((durationSeconds * 1000).toLong(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                _timerRemaining.value = (millisUntilFinished / 1000).toInt()
            }

            override fun onFinish() {
                _timerRemaining.value = 0
                _timerActive.value = false
                handleTimeOut()
            }
        }.start()
    }

    private fun cancelTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
        _timerActive.value = false
    }

    private fun handleTimeOut() {
        _isAnswerChecked.value = true
        val safeAmt = getSafePrizeOnIncorrect(_currentLevel.value)
        _wonAmount.value = safeAmt
        _gameFinishedReason.value = GameFinishReason.TIMEOUT

        saveWinningsToClerk(parseAmountToLong(safeAmt), _currentLevel.value - 1)
    }

    fun selectAnswer(optionValue: String) {
        if (_isAnswerChecked.value) return
        _selectedAnswer.value = optionValue
    }

    fun lockAndCheckAnswer() {
        val selected = _selectedAnswer.value ?: return
        val state = _questionState.value
        if (state !is QuestionState.Success) return
        val question = state.question

        cancelTimer()
        _isAnswerChecked.value = true

        if (selected == question.correctAnswer) {
            // Correct choice!
            val currentPrize = question.prizeAmount
            _wonAmount.value = currentPrize

            // Check if game is completed (Jackpot of 1 Crore / Level 15 completed!)
            if (_currentLevel.value == 15) {
                _gameFinishedReason.value = GameFinishReason.JACKPOT
                saveWinningsToClerk(10000000L, 15)
            }
        } else {
            // Wrong choice! Safe zones trigger.
            val safeAmt = getSafePrizeOnIncorrect(_currentLevel.value)
            _wonAmount.value = safeAmt
            _gameFinishedReason.value = GameFinishReason.WRONG_ANSWER
            saveWinningsToClerk(parseAmountToLong(safeAmt), _currentLevel.value - 1)
        }
    }

    fun proceedToNextLevel() {
        val nextLvl = _currentLevel.value + 1
        if (nextLvl <= 15) {
            _currentLevel.value = nextLvl
            loadQuestion(nextLvl)
        }
    }

    fun quitGameAndTakeCash() {
        cancelTimer()
        // If they quit, they take home the cash of the previous completed level
        val currentLvl = _currentLevel.value
        val quitAmount = if (currentLvl == 1) "Rs. 0" else QuestionBank.levelPrizes[currentLvl - 2]
        _wonAmount.value = quitAmount
        _gameFinishedReason.value = GameFinishReason.WALK_AWAY
        saveWinningsToClerk(parseAmountToLong(quitAmount), currentLvl - 1)
    }

    // --- LIFE LINES ACTIONS ---

    fun useFiftyFifty() {
        val state = _questionState.value
        if (state !is QuestionState.Success || _lifelineFiftyFiftyUsed.value || _isAnswerChecked.value) return

        val question = state.question
        val allOptions = listOf("A", "B", "C", "D")
        val wrongOptions = allOptions.filter { it != question.correctAnswer }.shuffled()
        
        // Disable two wrong options
        _disabledOptions.value = wrongOptions.take(2).toSet()
        _lifelineFiftyFiftyUsed.value = true
    }

    fun useFlipQuestion() {
        val state = _questionState.value
        if (state !is QuestionState.Success || _lifelineFlipUsed.value || _isAnswerChecked.value) return

        _lifelineFlipUsed.value = true
        loadQuestion(_currentLevel.value)
    }

    fun useAskAudience() {
        val state = _questionState.value
        if (state !is QuestionState.Success || _lifelineAudienceUsed.value || _isAnswerChecked.value) return

        val question = state.question
        val correctOpt = question.correctAnswer
        val isFiftyFiftyActive = _disabledOptions.value.isNotEmpty()

        val poll = mutableMapOf<String, Int>()

        if (isFiftyFiftyActive) {
            // Poll distributed between correct and the remaining wrong option
            val remainingOptions = listOf("A", "B", "C", "D").filter { !_disabledOptions.value.contains(it) }
            val wrongPart = remainingOptions.first { it != correctOpt }
            // Correct gets 65-85% depending on level
            val correctPercent = if (_currentLevel.value <= 5) (75..90).random() else if (_currentLevel.value <= 10) (60..78).random() else (48..65).random()
            poll[correctOpt] = correctPercent
            poll[wrongPart] = 100 - correctPercent
            // Disabled options get 0%
            _disabledOptions.value.forEach { poll[it] = 0 }
        } else {
            // Distribute across all 4 options safely
            val correctPercent = if (_currentLevel.value <= 5) (65..82).random() else if (_currentLevel.value <= 10) (47..68).random() else (36..52).random()
            poll[correctOpt] = correctPercent
            
            val remainingList = listOf("A", "B", "C", "D").filter { it != correctOpt }.shuffled()
            var leftover = 100 - correctPercent
            
            // Safe sequential distribution
            val rem1 = if (leftover > 3) (1..(leftover - 2)).random().coerceIn(1, leftover - 2) else 1
            leftover -= rem1
            val rem2 = if (leftover > 2) (1..(leftover - 1)).random().coerceIn(1, leftover - 1) else 1
            leftover -= rem2
            val rem3 = maxOf(0, leftover)
            
            poll[remainingList[0]] = rem1
            poll[remainingList[1]] = rem2
            poll[remainingList[2]] = rem3
        }

        _audiencePollResult.value = poll
        _lifelineAudienceUsed.value = true
    }

    fun usePhoneAFriend() {
        val state = _questionState.value
        if (state !is QuestionState.Success || _lifelinePhoneUsed.value || _isAnswerChecked.value) return

        val question = state.question
        val correctOpt = question.correctAnswer
        val remainingWrongOptions = listOf("A", "B", "C", "D").filter { it != correctOpt && !_disabledOptions.value.contains(it) }

        // Level determines the friend's certainty/accuracy
        val isFriendCorrect = when (_currentLevel.value) {
            in 1..5 -> true // 100% accurate
            in 6..10 -> (1..100).random() <= 80 // 80% accurate
            else -> (1..100).random() <= 55 // 55% accurate
        }

        val suggestedOption = if (isFriendCorrect) correctOpt else remainingWrongOptions.randomOrNull() ?: correctOpt
        val confidenceText = when (_currentLevel.value) {
            in 1..5 -> "میں 100 فیصد پراعتماد ہوں کہ درست جواب"
            in 6..10 -> "جہاں تک میری معلومات کا تعلق ہے، ممکنہ طور پر درست جواب"
            else -> "سوال تو کافی مشکل ہے، لیکن میرا اندازہ ہے کہ درست جواب"
        }

        val optionUrduChar = when (suggestedOption) {
            "A" -> "الف (A)"
            "B" -> "ب (B)"
            "C" -> "ج (C)"
            else -> "د (D)"
        }

        _phoneFriendMessage.value = "میرے دوست کا مشورہ:\n\"یار، $confidenceText **$optionUrduChar** ہے۔ میری دعا ہے آپ کامیاب ہوں!\""
        _lifelinePhoneUsed.value = true
    }

    fun dismissAudiencePoll() {
        _audiencePollResult.value = null
    }

    fun dismissPhoneFriend() {
        _phoneFriendMessage.value = null
    }

    // Utility Helpers
    private fun getSafePrizeOnIncorrect(level: Int): String {
        return when (level) {
            in 1..5 -> "Rs. 0" // below first zone
            in 5..10 -> "Rs. 10,000" // fell back to level 5 zone
            else -> "Rs. 320,000" // fell back to level 10 zone
        }
    }

    private fun parseAmountToLong(amt: String): Long {
        val cleaned = amt.replace("Rs. ", "").replace(",", "").trim()
        return cleaned.toLongOrNull() ?: 0L
    }

    private fun saveWinningsToClerk(amt: Long, levelReached: Int) {
        ClerkAuthManager.updateGameStats(context, amt, levelReached)
    }

    override fun onCleared() {
        super.onCleared()
        cancelTimer()
    }
}

enum class Screen {
    Splash,
    Dashboard,
    Game
}

enum class GameFinishReason {
    TIMEOUT,
    WRONG_ANSWER,
    WALK_AWAY,
    JACKPOT
}
