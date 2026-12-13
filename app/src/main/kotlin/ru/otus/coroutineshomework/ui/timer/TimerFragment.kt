package ru.otus.coroutineshomework.ui.timer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ru.otus.coroutineshomework.databinding.FragmentTimerBinding
import java.util.Locale
import kotlin.properties.Delegates
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class TimerFragment : Fragment() {

    private var _binding: FragmentTimerBinding? = null
    private val binding get() = _binding!!
    private var timerJob: Job? = null

    private lateinit var timeFlow: MutableStateFlow<Duration>

    private var started by Delegates.observable(false) { _, _, newValue ->
        setButtonsState(newValue)
        if (newValue) {
            startTimer()
        } else {
            stopTimer()
        }
    }

    private fun setButtonsState(started: Boolean) {
        with(binding) {
            btnStart.isEnabled = !started
            btnStop.isEnabled = started
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTimerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val initialTime = when {
            savedInstanceState != null -> savedInstanceState.getLong(TIME).milliseconds
            ::timeFlow.isInitialized -> timeFlow.value
            else -> Duration.ZERO
        }
        timeFlow = MutableStateFlow(initialTime)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                timeFlow.collect { elapsed ->
                    binding.time.text = elapsed.toDisplayString()
                }
            }
        }

        savedInstanceState?.let {
            started = it.getBoolean(STARTED)
        }
        setButtonsState(started)
        if (started) startTimer()
        with(binding) {
            btnStart.setOnClickListener {
                started = true
            }
            btnStop.setOnClickListener {
                started = false
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::timeFlow.isInitialized) {
            outState.putLong(TIME, timeFlow.value.inWholeMilliseconds)
        }
        outState.putBoolean(STARTED, started)
    }

    private fun startTimer() {
        if (timerJob?.isActive == true) return

        val tickMillis = 1L
        timerJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(tickMillis.milliseconds)
                timeFlow.emit(timeFlow.value + tickMillis.milliseconds)
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TIME = "time"
        private const val STARTED = "started"

        private fun Duration.toDisplayString(): String = String.format(
            Locale.getDefault(),
            "%02d:%02d.%03d",
            inWholeMinutes,
            inWholeSeconds % 60,
            inWholeMilliseconds % 1_000
        )
    }
}
