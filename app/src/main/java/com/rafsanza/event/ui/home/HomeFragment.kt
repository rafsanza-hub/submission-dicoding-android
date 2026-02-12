package com.rafsanza.event.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.rafsanza.event.databinding.FragmentHomeBinding
import com.rafsanza.event.ui.common.EventAdapter
import com.rafsanza.event.ui.common.EventViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var upcomingAdapter: EventAdapter
    private lateinit var finishedAdapter: EventAdapter
    private lateinit var searchAdapter: EventAdapter

    private val viewModel: EventViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root = binding.root

        // Adapter
        upcomingAdapter = EventAdapter()
        finishedAdapter = EventAdapter(true)
        searchAdapter = EventAdapter(true)

        // Setup RecyclerView
        binding.rvUpcoming.layoutManager = LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvUpcoming.adapter = upcomingAdapter

        binding.rvFinished.layoutManager = LinearLayoutManager(requireActivity())
        binding.rvFinished.adapter = finishedAdapter

        binding.rvSearch.layoutManager = LinearLayoutManager(requireActivity())   // ← baru
        binding.rvSearch.adapter = searchAdapter

        // SearchView
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.searchEvents(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrBlank()) {
                    viewModel.clearSearch()
                    showSearchResults(false)
                }
                return true
            }
        })

        // Observe data
        observeUpcoming()
        observeFinished()
        observeSearchResults()
        observeLoadingAndError()

        // Load data awal
        viewModel.getUpcomingEvents()
        viewModel.getFinishedEvents()

        // SwipeRefresh
        binding.swipeRefreshHome.setOnRefreshListener {
            viewModel.refreshUpcoming()
            viewModel.refreshFinished()
            viewModel.clearSearch()
            showSearchResults(false)
        }

        return root
    }


    private fun observeUpcoming() {
        viewModel.upcomingEvents.observe(viewLifecycleOwner) { list ->
            upcomingAdapter.submitList(list.take(5))   // max 5 seperti kriteria
        }
    }

    private fun observeFinished() {
        viewModel.finishedEvents.observe(viewLifecycleOwner) { list ->
            finishedAdapter.submitList(list.take(5))
        }
    }

    private fun observeSearchResults() {
        viewModel.searchResults.observe(viewLifecycleOwner) { list ->
            searchAdapter.submitList(list)
            showSearchResults(list.isNotEmpty())
        }
    }

    private fun observeLoadingAndError() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefreshHome.isRefreshing = isLoading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showSearchResults(show: Boolean) {
        binding.tvSearchTitle.visibility = if (show) View.VISIBLE else View.GONE
        binding.rvSearch.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}