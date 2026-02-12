package com.rafsanza.event.ui.upcomingevent

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.rafsanza.event.databinding.FragmentUpcomingEventBinding
import com.rafsanza.event.ui.common.EventAdapter
import com.rafsanza.event.ui.common.EventViewModel

class UpcomingEventFragment : Fragment() {

    private var _binding: FragmentUpcomingEventBinding? = null

    lateinit var adapter: EventAdapter

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val eventViewModel: EventViewModel by activityViewModels()

        _binding = FragmentUpcomingEventBinding.inflate(inflater, container, false)
        val root: View = binding.root

        adapter = EventAdapter(true)

        binding.swipeRefresh.setOnRefreshListener {
            eventViewModel.refreshUpcoming()
        }

        eventViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }

        eventViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
            }
        }

        eventViewModel.upcomingEvents.apply {
            binding.rvUpcoming.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvUpcoming.adapter = adapter
        }

        eventViewModel.upcomingEvents.observe(viewLifecycleOwner) { listEvent ->
            adapter.submitList(listEvent)
        }

        eventViewModel.getUpcomingEvents()

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
