package com.example.studymate;

import android.os.Bundle;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;

import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studymate.data.database.StudyMateDatabase;
import com.example.studymate.data.entity.Assignment;
import com.example.studymate.data.entity.Subject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddAssignmentActivity extends AppCompatActivity {

    // Database
    private StudyMateDatabase database;

    // Background thread for database operations
    private ExecutorService databaseExecutor;

    // Subjects list
    private List<Subject> subjectList;

    // UI Components
    private EditText etAssignmentTitle;
    private EditText etAssignmentDescription;

    private Spinner spinnerSubjects;

    private TextView txtDueDate;
    private TextView txtDueTime;

    private Button btnSaveAssignment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect XML Layout
        setContentView(R.layout.activity_add_assignment);

        // Initialize Database
        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        // Initialize Executor
        databaseExecutor = Executors.newSingleThreadExecutor();

        // Connect XML Components
        etAssignmentTitle = findViewById(R.id.etAssignmentTitle);

        etAssignmentDescription = findViewById(
                R.id.etAssignmentDescription
        );

        spinnerSubjects = findViewById(R.id.spinnerSubjects);

        txtDueDate = findViewById(R.id.txtDueDate);

        txtDueTime = findViewById(R.id.txtDueTime);

        btnSaveAssignment = findViewById(R.id.btnSaveAssignment);

        // Load Subjects into Spinner
        loadSubjectsIntoSpinner();

        // Due Date Click Listener
        txtDueDate.setOnClickListener(v -> {
            showDatePicker();
        });

        // Due Time Click Listener
        txtDueTime.setOnClickListener(v -> {
            showTimePicker();
        });

        // Save Assignment Button Click Listener
        btnSaveAssignment.setOnClickListener(v -> {
            saveAssignment();
        });

    }

    // Load Subjects from Room Database
    private void loadSubjectsIntoSpinner() {

        databaseExecutor.execute(() -> {

            subjectList = database.subjectDao().getAllSubjects();

            runOnUiThread(() -> {

                if (subjectList.isEmpty()) {

                    Toast.makeText(
                            AddAssignmentActivity.this,
                            "Please add a subject first!",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                // Create Subject Names List
                ArrayList<String> subjectNames = new ArrayList<>();

                for (Subject subject : subjectList) {

                    subjectNames.add(subject.getSubjectName());

                }

                // Create Spinner Adapter
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        AddAssignmentActivity.this,
                        android.R.layout.simple_spinner_item,
                        subjectNames
                );

                adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                );

                // Set Adapter to Spinner
                spinnerSubjects.setAdapter(adapter);

            });

        });

    }

    // Open Date Picker
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    String selectedDate = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    txtDueDate.setText(selectedDate);

                    txtDueDate.setTextColor(
                            getResources().getColor(
                                    android.R.color.black
                            )
                    );

                },
                year,
                month,
                day
        );

        datePickerDialog.show();
    }

    // Open Time Picker
    private void showTimePicker() {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    String selectedTime = String.format(
                            Locale.getDefault(),
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    txtDueTime.setText(selectedTime);

                    txtDueTime.setTextColor(
                            getResources().getColor(
                                    android.R.color.black
                            )
                    );

                },
                hour,
                minute,
                false
        );

        timePickerDialog.show();
    }

    // Save Assignment to Room Database
    private void saveAssignment() {

        // Get Assignment Title
        String title = etAssignmentTitle.getText().toString().trim();

        // Get Description
        String description = etAssignmentDescription.getText().toString().trim();

        // Validate Assignment Title
        if (title.isEmpty()) {

            etAssignmentTitle.setError(
                    "Please enter assignment title"
            );

            etAssignmentTitle.requestFocus();

            return;
        }

        // Validate Subject Selection
        if (subjectList == null || subjectList.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please add a subject first!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate Due Date
        String dueDate = txtDueDate.getText().toString();

        if (dueDate.equals("Select Due Date")) {

            Toast.makeText(
                    this,
                    "Please select due date!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate Due Time
        String dueTime = txtDueTime.getText().toString();

        if (dueTime.equals("Select Due Time")) {

            Toast.makeText(
                    this,
                    "Please select due time!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Get Selected Subject
        int selectedPosition = spinnerSubjects.getSelectedItemPosition();

        Subject selectedSubject = subjectList.get(selectedPosition);

        int subjectId = selectedSubject.getSubjectId();

        // Create Assignment Object
        Assignment assignment = new Assignment(
                title,
                description,
                subjectId,
                dueDate,
                dueTime
        );

        // Insert Assignment into Database
        databaseExecutor.execute(() -> {

            database.assignmentDao().insertAssignment(assignment);

            runOnUiThread(() -> {

                Toast.makeText(
                        AddAssignmentActivity.this,
                        "Assignment saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            });

        });

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseExecutor != null) {
            databaseExecutor.shutdown();
        }
    }
}
