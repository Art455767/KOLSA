package com.example.k.presentation.screens

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.k.R
import com.example.k.data.api.ApiService
import com.example.k.data.repository.WorkoutRepository

class WorkoutsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: TextView
    private lateinit var toolbar: Toolbar
    private lateinit var adapter: WorkoutsAdapter

    private val viewModel: WorkoutsViewModel by viewModels {
        WorkoutsViewModelFactory(
            WorkoutRepository(
                ApiService.Companion.create()
            )
        )
    }

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_workouts, container, false)

        recyclerView = view.findViewById(R.id.recyclerView)
        progressBar = view.findViewById(R.id.progressBar)
        emptyState = view.findViewById(R.id.emptyState)
        toolbar = view.findViewById(R.id.toolbar)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupToolbar()
    }

    private fun setupRecyclerView() {
        adapter = WorkoutsAdapter(emptyList()) { workout ->
            val fragment = PlayerFragment.newInstance(workout.id)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.filteredWorkouts.observe(viewLifecycleOwner) { workouts ->
            adapter.updateData(workouts)
            updateEmptyState(workouts.isEmpty())
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) ProgressBar.VISIBLE else ProgressBar.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun setupToolbar() {
        setHasOptionsMenu(true)
        (requireActivity() as AppCompatActivity).setSupportActionBar(toolbar)
        toolbar.title = "Тренировки"
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.filter_menu, menu)

        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.search(newText ?: "")
                return true
            }
        })

        val filterItem = menu.findItem(R.id.action_filter)
        filterItem.setOnMenuItemClickListener {
            showFilterDialog()
            true
        }
    }

    private fun showFilterDialog() {
        val types = arrayOf("Все", "Тренировка", "Эфир", "Комплекс")
        AlertDialog.Builder(requireContext())
            .setTitle("Фильтр по типу")
            .setItems(types) { _, which ->
                val type = when(which) {
                    0 -> null
                    1 -> 1
                    2 -> 2
                    3 -> 3
                    else -> null
                }
                viewModel.setFilter(type)
            }
            .show()
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        emptyState.visibility = if (isEmpty) TextView.VISIBLE else TextView.GONE
        recyclerView.visibility = if (isEmpty) RecyclerView.GONE else RecyclerView.VISIBLE
    }

    companion object {
        fun newInstance() = WorkoutsFragment()
    }
}