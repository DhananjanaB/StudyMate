package com.example.studymate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.studymate.data.database.StudyMateDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView txtSubjectCount;

    private StudyMateDatabase database;

    private ExecutorService databaseExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Initialize Database and Executor
        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        databaseExecutor = Executors.newSingleThreadExecutor();

        // Subject Count TextView
        txtSubjectCount = findViewById(R.id.txtSubjectCount);

        // Add Subject Button
        Button btnAddSubject = findViewById(R.id.btnAddSubject);

        btnAddSubject.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddSubjectActivity.class
            );

            startActivity(intent);

        });

        // Add Task Button
        Button btnAddTask = findViewById(R.id.btnAddTask);

        btnAddTask.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddAssignmentActivity.class
            );

            startActivity(intent);

        });

        // Subjects Card Navigation
        LinearLayout cardSubjects = findViewById(R.id.cardSubjects);

        cardSubjects.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    SubjectsActivity.class
            );

            startActivity(intent);

        });

        // Pending Tasks Card Navigation
        View cardPendingTasks = findViewById(R.id.cardPendingTasks);

        cardPendingTasks.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AssignmentsActivity.class
            );

            startActivity(intent);

        });

        // Load Subject Count
        loadSubjectCount();

    }

    // Load Subject Count from Room Database
    private void loadSubjectCount() {

        databaseExecutor.execute(() -> {

            int subjectCount = database.subjectDao().getSubjectCount();

            runOnUiThread(() -> {

                txtSubjectCount.setText(
                        String.format("%02d", subjectCount)
                );

            });

        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseExecutor != null) {
            loadSubjectCount();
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
