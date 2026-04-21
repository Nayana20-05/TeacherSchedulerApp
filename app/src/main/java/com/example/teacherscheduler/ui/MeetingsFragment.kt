package com.example.teacherscheduler.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.teacherscheduler.R
import com.example.teacherscheduler.data.Repository
import com.example.teacherscheduler.data.SettingsManager
import com.example.teacherscheduler.databinding.FragmentMeetingsBinding
import com.example.teacherscheduler.model.Meeting
import com.example.teacherscheduler.ui.adapter.MeetingAdapter
import com.example.teacherscheduler.util.fadeIn
import com.example.teacherscheduler.util.SwipeToDeleteCallback
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MeetingsFragment : Fragment() {

    private var _binding: FragmentMeetingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var meetingAdapter: MeetingAdapter
    private lateinit var repository: Repository
    private lateinit var settingsManager: SettingsManager

    private var allMeetings: List<Meeting> = emptyList()
    private var deletedMeeting: Meeting? = null

    private val addEditLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Auto update
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMeetingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.fadeIn()

        repository = Repository(requireContext())
        settingsManager = SettingsManager(requireContext())

        setupRecyclerView()
        setupSearch()
        setupSortButton()
        setupEmptyAction()
        setupAddButton()   // ✅ IMPORTANT
        setupObservers()
    }

    private fun setupRecyclerView() {
        meetingAdapter = MeetingAdapter(
            onEditClick = { meeting ->
                openAddMeetingScreen()
            },
            onDeleteClick = { meeting ->
                lifecycleScope.launch {
                    repository.deleteMeeting(meeting)
                }
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = meetingAdapter
        }

        val swipeHandler = object : SwipeToDeleteCallback(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val meeting = meetingAdapter.currentList[viewHolder.adapterPosition]

                lifecycleScope.launch {
                    deletedMeeting = meeting
                    repository.deleteMeeting(meeting)

                    Snackbar.make(binding.root, "${meeting.title} deleted", Snackbar.LENGTH_LONG)
                        .setAction("UNDO") {
                            deletedMeeting?.let {
                                lifecycleScope.launch {
                                    repository.insertMeeting(it)
                                    deletedMeeting = null
                                }
                            }
                        }.show()
                }
            }
        }

        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.recyclerView)
    }

    private fun setupAddButton() {
        // ✅ THIS IS THE REAL FIX
        binding.emptyActionButton?.setOnClickListener {
            openAddMeetingScreen()
        }
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.getAllActiveMeetings().collect { meetings ->

                    allMeetings = meetings
                    meetingAdapter.submitList(meetings)

                    binding.emptyView.visibility =
                        if (meetings.isEmpty()) View.VISIBLE else View.GONE
                    binding.recyclerView.visibility =
                        if (meetings.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterMeetings(s.toString())
            }
        })
    }

    private fun filterMeetings(query: String) {
        val filtered = if (query.isEmpty()) {
            allMeetings
        } else {
            allMeetings.filter {
                it.title.contains(query, true) ||
                        it.withWhom.contains(query, true) ||
                        it.location.contains(query, true)
            }
        }

        meetingAdapter.submitList(filtered)

        binding.emptyView.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun setupSortButton() {
        binding.sortButton?.setOnClickListener { }
    }

    private fun setupEmptyAction() {
        binding.emptyActionButton?.setOnClickListener {
            openAddMeetingScreen()
        }
    }

    private fun openAddMeetingScreen() {
        val intent = Intent(requireContext(), AddMeetingActivity::class.java)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}