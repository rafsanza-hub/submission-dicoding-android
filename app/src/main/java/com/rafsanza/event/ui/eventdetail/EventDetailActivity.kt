package com.rafsanza.event.ui.eventdetail

import android.content.Intent
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import com.bumptech.glide.Glide
import com.rafsanza.event.R
import com.rafsanza.event.data.model.Event
import com.rafsanza.event.databinding.ActivityEventDetailBinding
import androidx.core.net.toUri

class EventDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailBinding
    private val viewModel: DetailEventViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, -1)
        if (eventId != -1) {
            viewModel.getDetailEvent(eventId)
        } else {
            showToast(getString(R.string.invalid_event_id))
            finish()
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.event.observe(this) { event ->
            event?.let { setEventData(it) }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility =
                if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                showToast(it)
                if (!isFinishing) finish()
            }
        }
    }

    private fun setEventData(event: Event) {
        val imageUrl = event.imageLogo ?: event.mediaCover

        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .into(binding.ivEventImage)

        binding.collapsingToolbar.title = event.name
        binding.tvEventName.text = event.name

        binding.tvOwner.text =
            getString(R.string.owner_placeholder, event.ownerName ?: "-")

        binding.tvTime.text =
            getString(R.string.time_placeholder, event.beginTime ?: "-")

        val remainingQuota = (event.quota ?: 0) - (event.registrants ?: 0)
        binding.tvQuota.text =
            getString(R.string.quota_placeholder, remainingQuota)

        binding.tvDescription.text = HtmlCompat.fromHtml(
            event.description.orEmpty(),
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )
        binding.tvDescription.movementMethod = LinkMovementMethod.getInstance()

        binding.btnRegister.setOnClickListener {
            event.link?.let { url ->
                startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
            } ?: showToast(getString(R.string.link_not_available))
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        const val EXTRA_EVENT_ID = "EVENT_ID"
    }
}
