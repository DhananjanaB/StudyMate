package com.example.studymate;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.adapter.AssignmentAdapter;
import com.example.studymate.data.database.StudyMateDatabase;
import com.example.studymate.data.entity.Assignment;
import com.example.studymate.data.entity.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AssignmentsActivity extends AppCompatActivity {

    // UI Components
    private RecyclerView recyclerAssignments;

    private TextView txtAssignmentCount;
    private TextView txtNoAssignments;

    // Adapter and Lists
    private AssignmentAdapter assignmentAdapter;

    private List<Assignment> assignmentList;
    private List<Subject> subjectList;

    // Database
    private StudyMateDatabase database;

    private ExecutorService databaseExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_assignments);

        // Connect XML Components
        recyclerAssignments = findViewById(
                R.id.recyclerAssignments
        );

        txtAssignmentCount = findViewById(
                R.id.txtAssignmentCount
        );

        txtNoAssignments = findViewById(
                R.id.txtNoAssignments
        );

        // Initialize Database
        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        // Initialize Executor
        databaseExecutor = Executors.newSingleThreadExecutor();

        // Initialize Lists
        assignmentList = new ArrayList<>();
        subjectList = new ArrayList<>();

        // RecyclerView Layout Manager
        recyclerAssignments.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Load Assignments
        loadAssignments();

    }

    // Load Assignments and Subjects from Database
    private void loadAssignments() {

        databaseExecutor.execute(() -> {

            List<Assignment> assignments =
                    database.assignmentDao().getAllAssignments();

            List<Subject> subjects =
                    database.subjectDao().getAllSubjects();

            runOnUiThread(() -> {

                assignmentList.clear();
                assignmentList.addAll(assignments);

                subjectList.clear();
                subjectList.addAll(subjects);

                // Initialize Adapter
                assignmentAdapter = new AssignmentAdapter(
                        assignmentList,
                        subjectList,
                        new AssignmentAdapter.OnAssignmentActionListener() {

                            @Override
                            public void onCompleteAssignment(
                                    Assignment assignment) {

                                updateAssignment(assignment);
                            }

                            @Override
                            public void onDeleteAssignment(
                                    Assignment assignment) {

                                deleteAssignment(assignment);
                            }

                        }
                );

                recyclerAssignments.setAdapter(
                        assignmentAdapter
                );

                // Update Assignment Count
                txtAssignmentCount.setText(
                        "All Assignments (" + assignmentList.size() + ")"
                );

                // Show Empty Message
                if (assignmentList.isEmpty()) {

                    txtNoAssignments.setVisibility(
                            TextView.VISIBLE
                    );

                    recyclerAssignments.setVisibility(
                            RecyclerView.GONE
                    );

                } else {

                    txtNoAssignments.setVisibility(
                            TextView.GONE
                    );

                    recyclerAssignments.setVisibility(
                            RecyclerView.VISIBLE
                    );

                }

            });

        });

    }

    // Update Assignment Completion Status
    private void updateAssignment(Assignment assignment) {

        databaseExecutor.execute(() -> {

            database.assignmentDao().updateAssignment(assignment);

            runOnUiThread(() -> {

                Toast.makeText(
                        AssignmentsActivity.this,
                        assignment.isCompleted()
                                ? "Assignment completed!"
                                : "Assignment marked as pending!",
                        Toast.LENGTH_SHORT
                ).show();

                loadAssignments();

            });

        });

    }

    // Delete Assignment
    private void deleteAssignment(Assignment assignment) {

        databaseExecutor.execute(() -> {

            database.assignmentDao().deleteAssignment(assignment);

            runOnUiThread(() -> {

                Toast.makeText(
                        AssignmentsActivity.this,
                        "Assignment deleted successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                loadAssignments();

            });

        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseExecutor != null) {
            loadAssignments();
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }

    }

}
