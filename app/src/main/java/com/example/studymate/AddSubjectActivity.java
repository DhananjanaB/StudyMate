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

public class AddSubjectActivity extends AppCompatActivity {

    private EditText etSubjectName;
    private EditText etLecturerName;
    private Button btnSaveSubject;

    private View colorPurple;
    private View colorBlue;
    private View colorGreen;
    private View colorOrange;
    private View colorPink;

    private String selectedColor = "Purple";

    private ExecutorService databaseExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_subject);

        // Initialize database executor
        databaseExecutor = Executors.newSingleThreadExecutor();

        // Connect XML views
        etSubjectName = findViewById(R.id.etSubjectName);
        etLecturerName = findViewById(R.id.etLecturerName);
        btnSaveSubject = findViewById(R.id.btnSaveSubject);

        // Connect colour views
        colorPurple = findViewById(R.id.colorPurple);
        colorBlue = findViewById(R.id.colorBlue);
        colorGreen = findViewById(R.id.colorGreen);
        colorOrange = findViewById(R.id.colorOrange);
        colorPink = findViewById(R.id.colorPink);

        // Set default selected colour
        selectColor(colorPurple, "Purple");

        // Colour selection listeners
        colorPurple.setOnClickListener(v ->
                selectColor(colorPurple, "Purple"));

        colorBlue.setOnClickListener(v ->
                selectColor(colorBlue, "Blue"));

        colorGreen.setOnClickListener(v ->
                selectColor(colorGreen, "Green"));

        colorOrange.setOnClickListener(v ->
                selectColor(colorOrange, "Orange"));

        colorPink.setOnClickListener(v ->
                selectColor(colorPink, "Pink"));

        // Save subject button
        btnSaveSubject.setOnClickListener(v -> saveSubject());
    }

    // Select a colour
    private void selectColor(View selectedView, String colorName) {

        selectedColor = colorName;

        colorPurple.setAlpha(0.5f);
        colorBlue.setAlpha(0.5f);
        colorGreen.setAlpha(0.5f);
        colorOrange.setAlpha(0.5f);
        colorPink.setAlpha(0.5f);

        selectedView.setAlpha(1.0f);
    }

    // Save subject into Room Database
    private void saveSubject() {

        String subjectName =
                etSubjectName.getText().toString().trim();

        String lecturerName =
                etLecturerName.getText().toString().trim();

        // Validate subject name
        if (subjectName.isEmpty()) {

            etSubjectName.setError("Please enter subject name");
            etSubjectName.requestFocus();

            return;
        }

        // Create a new Subject object
        Subject subject = new Subject(
                subjectName,
                lecturerName,
                selectedColor
        );

        // Get database instance
        StudyMateDatabase database =
                StudyMateDatabase.getInstance(getApplicationContext());

        // Insert subject in background thread
        databaseExecutor.execute(() -> {

            database.subjectDao().insertSubject(subject);

            runOnUiThread(() -> {

                Toast.makeText(
                        AddSubjectActivity.this,
                        "Subject saved successfully!",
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
