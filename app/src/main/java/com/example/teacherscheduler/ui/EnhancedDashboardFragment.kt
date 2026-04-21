package com.example.teacherscheduler.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.teacherscheduler.R
import com.example.teacherscheduler.data.Repository
import com.example.teacherscheduler.databinding.FragmentDashboardBinding
import com.example.teacherscheduler.ui.adapter.ClassAdapter
import com.example.teacherscheduler.ui.adapter.MeetingAdapter
import com.example.teacherscheduler.ui.adapter.ToDoAdapter
import com.example.teacherscheduler.viewmodel.DashboardViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class EnhancedDashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val dashboardViewModel: DashboardViewModel by viewModels()

    private lateinit var classAdapter: ClassAdapter
    private lateinit var meetingAdapter: MeetingAdapter
    private lateinit var todoAdapter: ToDoAdapter
    private lateinit var repository: Repository

    private val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = Repository(requireContext())

        setupViews()
        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupViews() {
        binding.textViewDate.text = dateFormat.format(Date())
    }

    private fun setupRecyclerViews() {
        classAdapter = ClassAdapter(
            onEditClick = { classItem ->
                val intent = ModernAddEditClassActivity.newIntent(requireContext(), classItem.id)
                startActivity(intent)
            },
            onDeleteClick = { classItem ->
                dashboardViewModel.deleteClass(classItem)
            }
        )

        binding.recyclerViewClasses.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = classAdapter
            isNestedScrollingEnabled = false
        }

        meetingAdapter = MeetingAdapter(
            onEditClick = { meeting ->
                val intent = Intent(requireContext(), AddMeetingActivity::class.java)
                intent.putExtra(ModernAddEditMeetingActivity.EXTRA_MEETING_ID, meeting.id)
                startActivity(intent)
            },
            onDeleteClick = { meeting ->
                dashboardViewModel.deleteMeeting(meeting)
            }
        )

        binding.recyclerViewMeetings.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = meetingAdapter
            isNestedScrollingEnabled = false
        }

        todoAdapter = ToDoAdapter(
            onItemClick = { todo ->
                val intent = Intent(requireContext(), AddEditToDoActivity::class.java)
                intent.putExtra("TODO_ID", todo.id)
                startActivity(intent)
            },
            onCheckClick = { todo, isCompleted ->
                lifecycleScope.launch {
                    repository.toggleToDoCompletion(todo.id, isCompleted)
                }
            },
            onEditClick = { todo ->
                val intent = Intent(requireContext(), AddEditToDoActivity::class.java)
                intent.putExtra("TODO_ID", todo.id)
                startActivity(intent)
            },
            onDeleteClick = { todo ->
                lifecycleScope.launch {
                    repository.deleteToDo(todo)
                }
            }
        )

        binding.recyclerViewToDos.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = todoAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupClickListeners() {

        binding.buttonAddClass.setOnClickListener {
            startActivity(Intent(requireContext(), ModernAddEditClassActivity::class.java))
        }

        // ✅ FIXED HERE
        binding.buttonAddMeeting.setOnClickListener {
            startActivity(Intent(requireContext(), AddMeetingActivity::class.java))
        }

        binding.buttonAddToDo.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditToDoActivity::class.java))
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            dashboardViewModel.dashboardState.collectLatest { state ->
                classAdapter.submitList(state.todayClasses)
                meetingAdapter.submitList(state.upcomingMeetings)
                todoAdapter.submitList(state.urgentToDos)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}