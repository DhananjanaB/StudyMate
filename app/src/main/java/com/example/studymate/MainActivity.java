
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
    private TextView txtPendingCount;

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

        // Initialize Database
        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        // Initialize Executor
        databaseExecutor = Executors.newSingleThreadExecutor();

        // Connect TextViews
        txtSubjectCount = findViewById(R.id.txtSubjectCount);
        txtPendingCount = findViewById(R.id.txtPendingCount);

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

        // Exam Countdown Navigation
        TextView txtExamName = findViewById(R.id.txtExamName);
        TextView txtExamCountdown = findViewById(R.id.txtExamCountdown);

        View.OnClickListener examClickListener = v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    ExamsActivity.class
            );
            startActivity(intent);
        };

        txtExamName.setOnClickListener(examClickListener);
        txtExamCountdown.setOnClickListener(examClickListener);

        // Load Counts
        loadCounts();
    }

    // Load Subject and Pending Assignment Counts
    private void loadCounts() {

        databaseExecutor.execute(() -> {

            int subjectCount =
                    database.subjectDao().getSubjectCount();

            int pendingCount =
                    database.assignmentDao().getPendingAssignmentCount();

            runOnUiThread(() -> {

                txtSubjectCount.setText(
                        String.format("%02d", subjectCount)
                );

                txtPendingCount.setText(
                        String.format("%02d", pendingCount)
                );

            });

        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseExecutor != null) {
            loadCounts();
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
