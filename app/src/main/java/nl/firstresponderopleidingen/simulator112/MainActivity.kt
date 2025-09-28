package nl.firstresponderopleidingen.simulator112

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.widget.LinearLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.*

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var currentScreen = "splash"
    private lateinit var mainLayout: LinearLayout
    private lateinit var textToSpeech: TextToSpeech
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    private var currentStep = 0

    // NIEUWE VOICE PROPERTIES:
    private var maleVoice: Voice? = null
    private var femaleVoice: Voice? = null
    private var currentSpeaker = "centralist"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Maak hoofd layout
        mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        setContentView(mainLayout)

        // Initialiseer TTS en STT
        requestAudioPermission()
        textToSpeech = TextToSpeech(this, this)
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        showSplashScreen()
    }
    private fun requestAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 100)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech.setLanguage(Locale("nl", "NL"))

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                textToSpeech.language = Locale("en", "US")
                Toast.makeText(this, "Nederlandse stem niet beschikbaar, Engels gebruikt", Toast.LENGTH_SHORT).show()
            } else {
                textToSpeech.setSpeechRate(1.1f)
                textToSpeech.setPitch(1.0f)
                setupVoices()
            }
        }
    }
    // VOEG DEZE onInit FUNCTIE TOE:

    // Vervang je setupVoices() functie met deze natuurlijkere versie:

    // TIJDELIJKE DEBUG VERSIE - om te zien wat er gebeurt

    private fun setupVoices() {
        val voices = textToSpeech.voices

        // Debug: laat ALLE beschikbare stemmen zien
        voices?.let { voiceSet ->
            println("=== ALLE BESCHIKBARE STEMMEN ===")
            voiceSet.forEach { voice ->
                println("Naam: ${voice.name}")
                println("Locale: ${voice.locale}")
                println("Kwaliteit: ${voice.quality}")
                println("---")
            }
        }

        voices?.let { voiceSet ->

            // Zoek naar ALLE Nederlandse stemmen (inclusief Belgische voor nu)
            val allDutchVoices = voiceSet.filter { voice ->
                val locale = voice.locale
                locale.language == "nl"  // Gewoon alle Nederlandse stemmen
            }

            println("=== GEVONDEN NEDERLANDSE STEMMEN ===")
            allDutchVoices.forEach { voice ->
                println("${voice.name} - ${voice.locale} - Q:${voice.quality}")
            }

            if (allDutchVoices.isNotEmpty()) {
                // Pak gewoon de eerste twee verschillende stemmen
                maleVoice = allDutchVoices.firstOrNull()
                femaleVoice = allDutchVoices.getOrNull(1) ?: allDutchVoices.firstOrNull()

                println("GEKOZEN:")
                println("Male (centralist): ${maleVoice?.name}")
                println("Female (ambulance): ${femaleVoice?.name}")

            } else {
                println("GEEN NEDERLANDSE STEMMEN GEVONDEN - gebruik Engels")
                // Fallback naar Engels
                val englishVoices = voiceSet.filter { it.locale.language == "en" }
                maleVoice = englishVoices.firstOrNull()
                femaleVoice = englishVoices.getOrNull(1) ?: englishVoices.firstOrNull()
            }
        }
    }


    private fun speak(text: String, speaker: String = "centralist") {
        println("=== SPEAK CALLED ===")
        println("Text: $text")
        println("Speaker: $speaker")

        // Kies de juiste stem
        val voice = when (speaker) {
            "centralist" -> maleVoice
            "ambulance" -> femaleVoice
            else -> maleVoice
        }

        println("Gekozen voice: ${voice?.name}")

        // FORCEER de stem
        voice?.let {
            textToSpeech.voice = it
            println("Voice ingesteld op: ${it.name}")
        }

        // Probeer andere speech parameters
        textToSpeech.setSpeechRate(1.0f)  // Normale snelheid eerst
        textToSpeech.setPitch(if (speaker == "centralist") 0.8f else 1.2f)  // Duidelijk verschil

        // Eenvoudige parameters
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    private fun showSplashScreen() {
        mainLayout.removeAllViews()
        mainLayout.setBackgroundColor(Color.parseColor("#1a365d"))

        val splashLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER
        }

        val logoResourceId = try {
            resources.getIdentifier("first_responder_logo", "drawable", packageName)
        } catch (e: Exception) {
            0
        }

        if (logoResourceId != 0) {
            val logoImage = ImageView(this).apply {
                setImageResource(logoResourceId)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    weight = 1f
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                setPadding(60, 100, 60, 100)
            }
            splashLayout.addView(logoImage)
        } else {
            val textLogo = TextView(this).apply {
                text = "❤️\nEHBO\n112\nTrainer"
                textSize = 48f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setTypeface(Typeface.DEFAULT_BOLD)
                setLineSpacing(10f, 1.0f)
            }
            splashLayout.addView(textLogo)
        }

        mainLayout.addView(splashLayout)

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            showWelcomeScreen()
        }, 4000)
    }

    private fun showWelcomeScreen() {
        mainLayout.removeAllViews()
        mainLayout.setBackgroundColor(Color.parseColor("#1a365d"))

        val welcomeLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
            gravity = Gravity.CENTER
        }

        val logoText = TextView(this).apply {
            text = "🚨 EHBO 112 Trainer"
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 150, 0, 30)
            setTypeface(Typeface.DEFAULT_BOLD)
        }

        val subtitleText = TextView(this).apply {
            text = "Training Simulator met Spraakherkenning"
            textSize = 18f
            setTextColor(Color.parseColor("#ffa500"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 100)
        }

        val startButton = Button(this).apply {
            text = "Start 112 Training"
            textSize = 20f
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setTextColor(Color.WHITE)
            setPadding(20, 20, 20, 20)
            setOnClickListener {
                showDialerScreen()
            }
        }

        welcomeLayout.addView(logoText)
        welcomeLayout.addView(subtitleText)
        welcomeLayout.addView(startButton)
        mainLayout.addView(welcomeLayout)
    }

    private fun showDialerScreen() {
        mainLayout.removeAllViews()
        mainLayout.setBackgroundColor(Color.parseColor("#f5f5f5"))

        val dialerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 50, 30, 50)
        }

        val headerText = TextView(this).apply {
            text = "112 Simulator Training"
            textSize = 24f
            setTextColor(Color.parseColor("#1a365d"))
            gravity = Gravity.CENTER
            setTypeface(Typeface.DEFAULT_BOLD)
            setPadding(0, 0, 0, 40)
        }

        val numberDisplay = TextView(this).apply {
            text = ""
            textSize = 32f
            setTextColor(Color.parseColor("#333333"))
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.WHITE)
        }

        val instructionText = TextView(this).apply {
            text = "Toets 112 en druk op de groene belknop"
            textSize = 16f
            setTextColor(Color.parseColor("#666666"))
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 30)
        }

        val dialerGrid = GridLayout(this).apply {
            columnCount = 3
            setPadding(0, 0, 0, 30)
        }

        val buttonNumbers = arrayOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")

        buttonNumbers.forEach { number ->
            val dialButton = Button(this).apply {
                text = number
                textSize = 24f
                setTextColor(Color.parseColor("#1a365d"))
                setBackgroundColor(Color.WHITE)
                setPadding(15, 15, 15, 15)

                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    setMargins(5, 5, 5, 5)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
                layoutParams = params

                setOnClickListener {
                    val currentText = numberDisplay.text.toString()
                    numberDisplay.text = currentText + number
                }
            }
            dialerGrid.addView(dialButton)
        }

        val callControls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 0)
        }

        val backspaceButton = Button(this).apply {
            text = "⌫"
            textSize = 20f
            setBackgroundColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setPadding(30, 30, 30, 30)
            setOnClickListener {
                val currentText = numberDisplay.text.toString()
                if (currentText.isNotEmpty()) {
                    numberDisplay.text = currentText.dropLast(1)
                }
            }
        }

        val callButton = Button(this).apply {
            text = "📞"
            textSize = 24f
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setTextColor(Color.WHITE)
            setPadding(40, 30, 40, 30)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(40, 0, 0, 0)
            }
            layoutParams = params

            setOnClickListener {
                val number = numberDisplay.text.toString()
                if (number == "112") {
                    startCall()
                } else {
                    Toast.makeText(this@MainActivity, "Voor deze training belt u alleen 112", Toast.LENGTH_SHORT).show()
                }
            }
        }

        callControls.addView(backspaceButton)
        callControls.addView(callButton)

        dialerLayout.addView(headerText)
        dialerLayout.addView(numberDisplay)
        dialerLayout.addView(instructionText)
        dialerLayout.addView(dialerGrid)
        dialerLayout.addView(callControls)
        mainLayout.addView(dialerLayout)
    }

    private fun startCall() {
        currentStep = 0
        mainLayout.removeAllViews()
        mainLayout.setBackgroundColor(Color.parseColor("#1a365d"))

        val callLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 30, 30, 30)
        }

        val callHeader = TextView(this).apply {
            text = "112"
            textSize = 36f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(Typeface.DEFAULT_BOLD)
            setPadding(0, 20, 0, 20)
        }

        val recordingIndicator = TextView(this).apply {
            text = "● VERBONDEN - GESPREK ACTIEF"
            textSize = 16f
            setTextColor(Color.parseColor("#4CAF50"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 20)
        }

        val scrollView = android.widget.ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val conversationArea = TextView(this).apply {
            text = "Verbinden met 112...\n\n112: Wie wilt u spreken, politie, brandweer of ambulance?"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.parseColor("#2d5aa0"))
            id = android.R.id.text1
        }

        scrollView.addView(conversationArea)

        val instructionText = TextView(this).apply {
            text = "💬 Spreek gewoon hardop - de microfoon luistert automatisch"
            textSize = 14f
            setTextColor(Color.parseColor("#ffa500"))
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }

        val callControlsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 20)
        }

        val speakerButton = Button(this).apply {
            text = "🔊"
            textSize = 16f
            setBackgroundColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setPadding(15, 15, 15, 15)

            var speakerOn = false
            setOnClickListener {
                speakerOn = !speakerOn
                if (speakerOn) {
                    text = "🔇"
                    setBackgroundColor(Color.parseColor("#ffa500"))
                    setTextColor(Color.parseColor("#1a365d"))
                    Toast.makeText(this@MainActivity, "Luidspreker AAN", Toast.LENGTH_SHORT).show()
                } else {
                    text = "🔊"
                    setBackgroundColor(Color.parseColor("#757575"))
                    setTextColor(Color.WHITE)
                    Toast.makeText(this@MainActivity, "Luidspreker UIT", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val muteButton = Button(this).apply {
            text = "🎤"
            textSize = 16f
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setTextColor(Color.WHITE)
            setPadding(20, 15, 20, 15)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(20, 0, 20, 0)
            }
            layoutParams = params

            var micMuted = false
            setOnClickListener {
                micMuted = !micMuted
                if (micMuted) {
                    text = "🚫"
                    setBackgroundColor(Color.parseColor("#f44336"))
                    Toast.makeText(this@MainActivity, "Microfoon GEDEMPT", Toast.LENGTH_SHORT).show()
                    // Stop listening als gedempt
                    speechRecognizer?.stopListening()
                    isListening = false
                } else {
                    text = "🎤"
                    setBackgroundColor(Color.parseColor("#4CAF50"))
                    Toast.makeText(this@MainActivity, "Microfoon ACTIEF", Toast.LENGTH_SHORT).show()
                    // Start automatisch listening
                    startContinuousListening()
                }
            }
        }

        val endCallButton = Button(this).apply {
            text = "📞"
            textSize = 18f
            setBackgroundColor(Color.parseColor("#f44336"))
            setTextColor(Color.WHITE)
            setPadding(20, 15, 20, 15)
            setOnClickListener {
                endCall()
            }
        }

        callControlsLayout.addView(speakerButton)
        callControlsLayout.addView(muteButton)
        callControlsLayout.addView(endCallButton)

        callLayout.addView(callHeader)
        callLayout.addView(recordingIndicator)
        callLayout.addView(scrollView)
        callLayout.addView(instructionText)
        callLayout.addView(callControlsLayout)
        mainLayout.addView(callLayout)

        // Start het gesprek met Nederlandse spraak EN automatische listening
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            speak("112, wie wilt u spreken, politie, brandweer of ambulance?")
            // Start automatisch luisteren na 3 seconden
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                startContinuousListening()
            }, 3000)
        }, 2000)
    }

    // Nieuwe functie voor continue luisteren (zoals echte telefoon)
    private fun startContinuousListening() {
        if (!isListening && ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startListening()

            // Herstart automatisch na een pauze (zoals echte telefoon)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (!isListening) {
                    startContinuousListening()
                }
            }, 5000)
        }
    }

    private fun startListening() {
        if (!isListening && ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "nl-NL")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }

            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    updateListeningIndicator("🎤 Luisteren...")
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        val spokenText = matches[0].lowercase()
                        processSpokenInput(spokenText)
                    }
                    isListening = false
                    updateListeningIndicator("🎤 Tap om te spreken")
                }

                override fun onError(error: Int) {
                    isListening = false
                    updateListeningIndicator("🎤 Tap om opnieuw te proberen")
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            speechRecognizer?.startListening(intent)
        }
    }

    private fun updateListeningIndicator(text: String) {
        try {
            val parentLayout = mainLayout.getChildAt(0) as LinearLayout
            val instructionText = parentLayout.getChildAt(3) as TextView
            when {
                text.contains("Luisteren") -> instructionText.text = "🎧 Luistert naar uw antwoord..."
                text.contains("Tap om te spreken") -> instructionText.text = "💬 Spreek gewoon hardop - microfoon is actief"
                text.contains("opnieuw") -> instructionText.text = "⚠️ Geen spraak gedetecteerd - spreek duidelijk"
                else -> instructionText.text = text
            }
        } catch (e: Exception) {
            // Veilig negeren als layout nog niet klaar is
        }
    }

    private fun processSpokenInput(spokenText: String) {
        when (currentStep) {
            0 -> { // Wachten op "ambulance"
                if (spokenText.contains("ambulance")) {
                    simulateAmbulanceResponse()
                } else if (spokenText.contains("brandweer")) {
                    speak("U wordt doorverbonden met de brandweer...")
                    // Hier kun je later brandweer protocol toevoegen
                } else if (spokenText.contains("politie")) {
                    speak("U wordt doorverbonden met de politie...")
                    // Hier kun je later politie protocol toevoegen
                } else {
                    speak("Ik hoorde: $spokenText. Zeg ambulance, brandweer of politie.")
                }
            }
            1 -> { // Wachten op adres
                if (spokenText.length > 3) {
                    continueProtocol()
                } else {
                    speak("Ik hoorde: $spokenText. Kunt u het volledige adres geven?")
                }
            }
            2 -> { // Wachten op situatiebeschrijving
                if (spokenText.length > 5) {
                    finalProtocolStep()
                } else {
                    speak("Ik hoorde: $spokenText. Kunt u meer details geven over de situatie?")
                }
            }
            3 -> { // Laatste stap - protocol voltooid
                Toast.makeText(this, "🎉 Protocol voltooid! U zei: $spokenText", Toast.LENGTH_LONG).show()
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    endCall()
                }, 2000)
            }
        }
    }

    private fun simulateAmbulanceResponse() {
        currentStep = 1

        val conversationArea = findViewById<TextView>(android.R.id.text1)

        conversationArea?.text = """
112: Wie wilt u spreken, politie, brandweer of ambulance?
U: Ambulance

112: U wordt doorverbonden met de ambulancedienst...

Ambulance: Wat is het adres van het noodgeval?
        """.trimIndent()

        updateListeningIndicator("🎧 Geef het adres")

        speak("U wordt doorverbonden met de ambulancedienst. Wat is het adres van het noodgeval?")

        // Herstart automatisch luisteren
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            startContinuousListening()
        }, 4000)
    }

    private fun continueProtocol() {
        currentStep = 2

        val conversationArea = findViewById<TextView>(android.R.id.text1)

        conversationArea?.text = """
Ambulance: Wat is het adres van het noodgeval?
U: [Adres gegeven]

Ambulance: Wat is er gebeurd?
Ambulance: Hoeveel slachtoffers zijn er?
Ambulance: Is het slachtoffer bij bewustzijn?
        """.trimIndent()

        updateListeningIndicator("💬 Beantwoord de vragen")

        speak("Wat is er gebeurd? Hoeveel slachtoffers zijn er? Is het slachtoffer bij bewustzijn?")

        // Herstart automatisch luisteren
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            startContinuousListening()
        }, 6000)
    }

    private fun finalProtocolStep() {
        currentStep = 3

        val conversationArea = findViewById<TextView>(android.R.id.text1)

        conversationArea?.text = """
Ambulance: [Alle vragen beantwoord]

Ambulance: Ademt het slachtoffer normaal?

Ambulance: Hulp is onderweg. Blijft u aan de lijn tot de ambulance er is.

✅ PROTOCOL VOLTOOID!
Training geslaagd.
        """.trimIndent()

        updateListeningIndicator("🎉 Training voltooid! Zeg iets om af te sluiten")

        speak("Hulp is onderweg. Het protocol is volledig doorlopen. Uitstekend gedaan!")
    }

    private fun endCall() {
        Toast.makeText(this, "Gesprek beëindigd. Training voltooid!", Toast.LENGTH_LONG).show()
        showEvaluationScreen()
    }

    private fun showEvaluationScreen() {
        mainLayout.removeAllViews()
        mainLayout.setBackgroundColor(Color.parseColor("#f5f5f5"))

        val evaluationLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(30, 50, 30, 50)
        }

        val headerText = TextView(this).apply {
            text = "Training Voltooid ✅"
            textSize = 28f
            setTextColor(Color.parseColor("#1a365d"))
            gravity = Gravity.CENTER
            setTypeface(Typeface.DEFAULT_BOLD)
            setPadding(0, 0, 0, 40)
        }

        val subtitleText = TextView(this).apply {
            text = "Wat wilt u doen?"
            textSize = 18f
            setTextColor(Color.parseColor("#666666"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 50)
        }

        val playbackButton = Button(this).apply {
            text = "🎧 Opname Terugluisteren"
            textSize = 18f
            setBackgroundColor(Color.parseColor("#2196F3"))
            setTextColor(Color.WHITE)
            setPadding(30, 25, 30, 25)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 20)
            }
            layoutParams = params

            setOnClickListener {
                simulatePlayback()
            }
        }

        val deleteButton = Button(this).apply {
            text = "🗑️ Opname Verwijderen"
            textSize = 18f
            setBackgroundColor(Color.parseColor("#FF9800"))
            setTextColor(Color.WHITE)
            setPadding(30, 25, 30, 25)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 20)
            }
            layoutParams = params

            setOnClickListener {
                deleteRecording()
            }
        }

        val restartButton = Button(this).apply {
            text = "🔄 Opnieuw Starten"
            textSize = 18f
            setBackgroundColor(Color.parseColor("#4CAF50"))
            setTextColor(Color.WHITE)
            setPadding(30, 25, 30, 25)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, 20)
            }
            layoutParams = params

            setOnClickListener {
                restartTraining()
            }
        }

        val exitButton = Button(this).apply {
            text = "❌ App Afsluiten"
            textSize = 18f
            setBackgroundColor(Color.parseColor("#f44336"))
            setTextColor(Color.WHITE)
            setPadding(30, 25, 30, 25)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            layoutParams = params

            setOnClickListener {
                exitApp()
            }
        }

        evaluationLayout.addView(headerText)
        evaluationLayout.addView(subtitleText)
        evaluationLayout.addView(playbackButton)
        evaluationLayout.addView(deleteButton)
        evaluationLayout.addView(restartButton)
        evaluationLayout.addView(exitButton)
        mainLayout.addView(evaluationLayout)
    }

    private fun simulatePlayback() {
        Toast.makeText(this, "🎧 Opname wordt afgespeeld...", Toast.LENGTH_LONG).show()
    }

    private fun deleteRecording() {
        Toast.makeText(this, "🗑️ Opname verwijderd!", Toast.LENGTH_SHORT).show()
    }

    private fun restartTraining() {
        Toast.makeText(this, "🔄 Training wordt opnieuw gestart...", Toast.LENGTH_SHORT).show()
        currentStep = 0
        showWelcomeScreen()
    }

    private fun exitApp() {
        Toast.makeText(this, "👋 Data wordt gewist en app wordt afgesloten...", Toast.LENGTH_SHORT).show()
        clearAllData()
        showFinalSplash()
    }

    private fun clearAllData() {
        try {
            val cacheDir = externalCacheDir
            cacheDir?.listFiles()?.forEach { file ->
                if (file.name.contains("112_training")) {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            // Continue
        }
    }

    private fun showFinalSplash() {
        mainLayout.removeAllViews()
        mainLayout.setBackgroundColor(Color.parseColor("#1a365d"))

        val finalLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            gravity = Gravity.CENTER
        }

        val textLogo = TextView(this).apply {
            text = "❤️\nEHBO\n112\nTrainer"
            textSize = 48f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(Typeface.DEFAULT_BOLD)
            setLineSpacing(10f, 1.0f)
        }

        val thankYouText = TextView(this).apply {
            text = "Bedankt voor het volgen van de training!"
            textSize = 18f
            setTextColor(Color.parseColor("#ffa500"))
            gravity = Gravity.CENTER
            setPadding(0, 50, 0, 0)
        }

        finalLayout.addView(textLogo)
        finalLayout.addView(thankYouText)
        mainLayout.addView(finalLayout)

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            finishAffinity()
        }, 3000)
    }
}