package com.example.studymate;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studymate.data.database.StudyMateDatabase;
import com.example.studymate.data.entity.Subject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditSubjectActivity extends AppCompatActivity {

    private EditText editEtSubjectName;
    private EditText editEtLecturerName;

    private Button btnUpdateSubject;

    private View editColorPurple;
    private View editColorBlue;
    private View editColorGreen;
    private View editColorOrange;
    private View editColorPink;

    private String selectedColor = "Purple";

    private int subjectId;

    private Subject currentSubject;

    private StudyMateDatabase database;

    private ExecutorService databaseExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_subject);

        databaseExecutor = Executors.newSingleThreadExecutor();

        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        // Get Subject ID from Intent
        subjectId = getIntent().getIntExtra("subjectId", -1);

        // Connect XML components
        editEtSubjectName = findViewById(R.id.editEtSubjectName);
        editEtLecturerName = findViewById(R.id.editEtLecturerName);

        btnUpdateSubject = findViewById(R.id.btnUpdateSubject);

        editColorPurple = findViewById(R.id.editColorPurple);
        editColorBlue = findViewById(R.id.editColorBlue);
        editColorGreen = findViewById(R.id.editColorGreen);
        editColorOrange = findViewById(R.id.editColorOrange);
        editColorPink = findViewById(R.id.editColorPink);

        // Set colour click listeners
        editColorPurple.setOnClickListener(v ->
                selectColor(editColorPurple, "Purple"));

        editColorBlue.setOnClickListener(v ->
                selectColor(editColorBlue, "Blue"));

        editColorGreen.setOnClickListener(v ->
                selectColor(editColorGreen, "Green"));

        editColorOrange.setOnClickListener(v ->
                selectColor(editColorOrange, "Orange"));

        editColorPink.setOnClickListener(v ->
                selectColor(editColorPink, "Pink"));

        // Load existing subject details
        loadSubject();

        // Update button
        btnUpdateSubject.setOnClickListener(v ->
                updateSubject());
    }

    // Load Subject from Database
    private void loadSubject() {

        if (subjectId == -1) {
            Toast.makeText(
                    this,
                    "Subject not found!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        databaseExecutor.execute(() -> {

            currentSubject = database.subjectDao()
                    .getSubjectById(subjectId);

            runOnUiThread(() -> {

                if (currentSubject == null) {

                    Toast.makeText(
                            EditSubjectActivity.this,
                            "Subject not found!",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                    return;
                }

                editEtSubjectName.setText(
                        currentSubject.getSubjectName()
                );

                editEtLecturerName.setText(
                        currentSubject.getLecturerName()
                );

                selectedColor = currentSubject.getSubjectColor();

                // Highlight existing colour
                selectColorByName(selectedColor);

            });

        });
    }

    // Select Subject Colour
    private void selectColor(View selectedView, String colorName) {

        selectedColor = colorName;

        editColorPurple.setAlpha(0.5f);
        editColorBlue.setAlpha(0.5f);
        editColorGreen.setAlpha(0.5f);
        editColorOrange.setAlpha(0.5f);
        editColorPink.setAlpha(0.5f);

        selectedView.setAlpha(1.0f);
    }

    // Select colour using colour name
    private void selectColorByName(String colorName) {

        switch (colorName) {

            case "Blue":
                selectColor(editColorBlue, "Blue");
                break;

            case "Green":
                selectColor(editColorGreen, "Green");
                break;

            case "Orange":
                selectColor(editColorOrange, "Orange");
                break;

            case "Pink":
                selectColor(editColorPink, "Pink");
                break;

            case "Purple":
            default:
                selectColor(editColorPurple, "Purple");
                break;
        }
    }

    // Update Subject
    private void updateSubject() {

        String subjectName = editEtSubjectName.getText()
                .toString().trim();

        String lecturerName = editEtLecturerName.getText()
                .toString().trim();

        if (subjectName.isEmpty()) {

            editEtSubjectName.setError(
                    "Please enter subject name"
            );

            editEtSubjectName.requestFocus();
            return;
        }

        if (currentSubject == null) {
            return;
        }

        currentSubject.setSubjectName(subjectName);
        currentSubject.setLecturerName(lecturerName);
        currentSubject.setSubjectColor(selectedColor);

        databaseExecutor.execute(() -> {

            database.subjectDao().updateSubject(currentSubject);

            runOnUiThread(() -> {

                Toast.makeText(
                        EditSubjectActivity.this,
                        "Subject updated successfully!",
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