package com.rafsanza.event.ui.finishedevent

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.rafsanza.event.databinding.FragmentFinishedEventBinding
import com.rafsanza.event.ui.common.EventAdapter
import com.rafsanza.event.ui.common.EventViewModel

/**
 * A fragment representing a list of Items.
 */
class FinishedEventFragment : Fragment() {
    private var _binding: FragmentFinishedEventBinding? = null

    lateinit var adapter: EventAdapter

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val eventViewModel: EventViewModel by activityViewModels()


        _binding = FragmentFinishedEventBinding.inflate(inflater, container, false)
        val root: View = binding.root

        adapter = EventAdapter(true)

        binding.swipeRefresh.setOnRefreshListener {
            eventViewModel.refreshFinished()
        }

        eventViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }

        eventViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
            }
        }

        eventViewModel.finishedEvents.apply {

            binding.rvFinished.layoutManager = LinearLayoutManager(context)
            binding.rvFinished.adapter = adapter
        }

        eventViewModel.finishedEvents.observe(viewLifecycleOwner) { listEvent ->
            adapter.submitList(listEvent)
        }

        eventViewModel.getFinishedEvents()

        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}