package com.livmic.app.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.livmic.app.domain.AudioUseCase

class AboutViewModel(
    application: Application,
    private val audioUseCase: AudioUseCase
) : AndroidViewModel(application) {

    val appName = MutableLiveData("LivMic")
    val buildVersion = MutableLiveData("Alpha")
    val streaming = MutableLiveData(false)

    init {
        streaming.value = audioUseCase.isRunning()
    }
}
