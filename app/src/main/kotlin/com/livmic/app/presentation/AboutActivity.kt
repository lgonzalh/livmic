package com.livmic.app.presentation

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.livmic.app.R
import com.livmic.app.databinding.ActivityAboutBinding
import com.livmic.app.di.AppModule

class AboutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAboutBinding
    private lateinit var viewModel: AboutViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val appModule = AppModule(application)
        viewModel = ViewModelProvider(this, MainViewModelFactory(
            application,
            appModule.audioUseCase,
            appModule.bluetoothUseCase,
            appModule.permissionUseCase(this)
        ))[AboutViewModel::class.java]

        binding.tvAboutName.text = viewModel.appName.value
        binding.tvAboutVersion.text = "Build: ${viewModel.buildVersion.value}"

        val open: (String) -> Unit = { url ->
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }

        binding.btnWeb.setOnClickListener { open(getString(R.string.about_web_url)) }
        binding.btnGithub.setOnClickListener { open(getString(R.string.about_github_url)) }
        binding.btnLinkedin.setOnClickListener { open(getString(R.string.about_linkedin_url)) }
        binding.btnEmail.setOnClickListener { open(getString(R.string.about_email_url)) }

        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
