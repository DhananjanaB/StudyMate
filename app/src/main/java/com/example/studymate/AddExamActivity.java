
package com.example.studymate;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studymate.data.database.StudyMateDatabase;
import com.example.studymate.data.entity.Exam;
import com.example.studymate.data.entity.Subject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddExamActivity extends AppCompatActivity {

    private StudyMateDatabase database;
    private ExecutorService databaseExecutor;

    private List<Subject> subjectList;

    private EditText etExamName;
    private EditText etExamDescription;

    private Spinner spinnerExamSubjects;

    private TextView txtExamDate;
    private TextView txtExamTime;

    private Button btnSaveExam;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_exam);

        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        databaseExecutor = Executors.newSingleThreadExecutor();

        etExamName = findViewById(R.id.etExamName);
        etExamDescription = findViewById(R.id.etExamDescription);

        spinnerExamSubjects = findViewById(R.id.spinnerExamSubjects);

        txtExamDate = findViewById(R.id.txtExamDate);
        txtExamTime = findViewById(R.id.txtExamTime);

        btnSaveExam = findViewById(R.id.btnSaveExam);

        loadSubjectsIntoSpinner();

        txtExamDate.setOnClickListener(v -> showDatePicker());

        txtExamTime.setOnClickListener(v -> showTimePicker());

        btnSaveExam.setOnClickListener(v -> saveExam());
    }

    // Load Subjects into Spinner
    private void loadSubjectsIntoSpinner() {

        databaseExecutor.execute(() -> {

            subjectList = database.subjectDao().getAllSubjects();

            runOnUiThread(() -> {

                if (subjectList.isEmpty()) {

                    Toast.makeText(
                            AddExamActivity.this,
                            "Please add a subject first!",
                            Toast.LENGTH_SHORT
                    ).show();

                    btnSaveExam.setEnabled(false);

                    return;
                }

                ArrayList<String> subjectNames = new ArrayList<>();

                for (Subject subject : subjectList) {
                    subjectNames.add(subject.getSubjectName());
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        AddExamActivity.this,
                        android.R.layout.simple_spinner_item,
                        subjectNames
                );

                adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                );

                spinnerExamSubjects.setAdapter(adapter);
            });
        });
    }

    // Date Picker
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

                    txtExamDate.setText(selectedDate);
                    txtExamDate.setTextColor(
                            getResources().getColor(android.R.color.black)
                    );
                },
                year,
                month,
                day
        );

        datePickerDialog.show();
    }

    // Time Picker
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

                    txtExamTime.setText(selectedTime);

                    txtExamTime.setTextColor(
                            getResources().getColor(android.R.color.black)
                    );
                },
                hour,
                minute,
                false
        );

        timePickerDialog.show();
    }

    // Save Exam
    private void saveExam() {

        String examName = etExamName.getText().toString().trim();

        String description = etExamDescription.getText().toString().trim();

        if (examName.isEmpty()) {

            etExamName.setError("Please enter exam name");
            etExamName.requestFocus();

            return;
        }

        if (subjectList == null || subjectList.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please add a subject first!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String examDate = txtExamDate.getText().toString();

        if (examDate.equals("Select Exam Date")) {

            Toast.makeText(
                    this,
                    "Please select exam date!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String examTime = txtExamTime.getText().toString();

        if (examTime.equals("Select Exam Time")) {

            Toast.makeText(
                    this,
                    "Please select exam time!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int selectedPosition =
                spinnerExamSubjects.getSelectedItemPosition();

        Subject selectedSubject = subjectList.get(selectedPosition);

        int subjectId = selectedSubject.getSubjectId();

        Exam exam = new Exam(
                examName,
                subjectId,
                examDate,
                examTime,
                description
        );

        databaseExecutor.execute(() -> {

            database.examDao().insertExam(exam);

            runOnUiThread(() -> {

                Toast.makeText(
                        AddExamActivity.this,
                        "Exam saved successfully!",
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
