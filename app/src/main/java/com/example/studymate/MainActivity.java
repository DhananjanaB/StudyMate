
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
import com.example.studymate.data.entity.Exam;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView txtSubjectCount;
    private TextView txtPendingCount;
    private TextView txtExamName;
    private TextView txtExamCountdown;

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

        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        databaseExecutor = Executors.newSingleThreadExecutor();

        txtSubjectCount = findViewById(R.id.txtSubjectCount);
        txtPendingCount = findViewById(R.id.txtPendingCount);
        txtExamName = findViewById(R.id.txtExamName);
        txtExamCountdown = findViewById(R.id.txtExamCountdown);

        Button btnAddSubject = findViewById(R.id.btnAddSubject);

        btnAddSubject.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AddSubjectActivity.class
            ));
        });

        Button btnAddTask = findViewById(R.id.btnAddTask);

        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AddAssignmentActivity.class
            ));
        });

        LinearLayout cardSubjects = findViewById(R.id.cardSubjects);

        cardSubjects.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    SubjectsActivity.class
            ));
        });

        View cardPendingTasks = findViewById(R.id.cardPendingTasks);

        cardPendingTasks.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AssignmentsActivity.class
            ));
        });

        View.OnClickListener examClickListener = v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    ExamsActivity.class
            ));
        };

        txtExamName.setOnClickListener(examClickListener);
        txtExamCountdown.setOnClickListener(examClickListener);

        loadDashboardData();
    }

    private void loadDashboardData() {

        databaseExecutor.execute(() -> {

            int subjectCount =
                    database.subjectDao().getSubjectCount();

            int pendingCount =
                    database.assignmentDao().getPendingAssignmentCount();

            List<Exam> examList =
                    database.examDao().getUpcomingExams();

            runOnUiThread(() -> {

                txtSubjectCount.setText(
                        String.format("%02d", subjectCount)
                );

                txtPendingCount.setText(
                        String.format("%02d", pendingCount)
                );

                updateExamCountdown(examList);
            });
        });
    }

    private void updateExamCountdown(List<Exam> examList) {

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        dateFormat.setLenient(false);

        Calendar today = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Exam nextExam = null;
        long minimumDifference = Long.MAX_VALUE;

        for (Exam exam : examList) {

            try {

                Date examDate = dateFormat.parse(exam.getExamDate());

                if (examDate == null) {
                    continue;
                }

                Calendar examCalendar = Calendar.getInstance();
                examCalendar.setTime(examDate);

                examCalendar.set(Calendar.HOUR_OF_DAY, 0);
                examCalendar.set(Calendar.MINUTE, 0);
                examCalendar.set(Calendar.SECOND, 0);
                examCalendar.set(Calendar.MILLISECOND, 0);

                long difference =
                        examCalendar.getTimeInMillis()
                                - today.getTimeInMillis();

                if (difference >= 0 && difference < minimumDifference) {

                    minimumDifference = difference;
                    nextExam = exam;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (nextExam == null) {

            txtExamName.setText("No Upcoming Exams");
            txtExamCountdown.setText("Add your next examination");

            return;
        }

        long daysLeft =
                minimumDifference / (24 * 60 * 60 * 1000);

        txtExamName.setText(nextExam.getExamName());

        if (daysLeft == 0) {
            txtExamCountdown.setText("Exam is Today!");
        } else if (daysLeft == 1) {
            txtExamCountdown.setText("1 Day Remaining");
        } else {
            txtExamCountdown.setText(daysLeft + " Days Remaining");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseExecutor != null) {
            loadDashboardData();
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
