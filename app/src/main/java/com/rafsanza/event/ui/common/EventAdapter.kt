package com.rafsanza.event.ui.common

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.rafsanza.event.data.model.Event
import com.rafsanza.event.databinding.CardEventBinding
import com.rafsanza.event.ui.eventdetail.EventDetailActivity

class EventAdapter(
    private val isBigCard: Boolean = false,
) :
    ListAdapter<Event, EventAdapter.MyViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        val binding = CardEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val layoutParams = binding.root.layoutParams

        if (isBigCard) {
            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
        } else {
            val widthInPx = (200 * parent.context.resources.displayMetrics.density).toInt()
            layoutParams.width = widthInPx
        }

        binding.root.layoutParams = layoutParams
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val event = getItem(position)
        holder.bind(event)
    }

    inner class MyViewHolder(
        val binding: CardEventBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(event: Event) {
            Glide.with(binding.root.context)
                .load(event.mediaCover)
                .into(binding.imgEvent)
            binding.tvTitle.text = event.name
            binding.tvDate.text = event.beginTime?.substring(0, 10) ?: "-"

            binding.root.setOnClickListener {
                val intent = Intent(itemView.context, EventDetailActivity::class.java)
                intent.putExtra("EVENT_ID", event.id)
                itemView.context.startActivity(intent)
            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Event>() {
            override fun areItemsTheSame(oldItem: Event, newItem: Event): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: Event, newItem: Event): Boolean {
                return oldItem == newItem
            }
        }
    }
}