package com.example.studymate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.adapter.ExamAdapter;
import com.example.studymate.data.database.StudyMateDatabase;
import com.example.studymate.data.entity.Exam;
import com.example.studymate.data.entity.Subject;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExamsActivity extends AppCompatActivity {

    private StudyMateDatabase database;
    private ExecutorService databaseExecutor;

    private RecyclerView recyclerExams;
    private TextView txtExamCount;
    private TextView txtNoExams;

    private Button btnAddExam;

    private ExamAdapter examAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_exams);

        database = StudyMateDatabase.getInstance(getApplicationContext());
        databaseExecutor = Executors.newSingleThreadExecutor();

        recyclerExams = findViewById(R.id.recyclerExams);
        txtExamCount = findViewById(R.id.txtExamCount);
        txtNoExams = findViewById(R.id.txtNoExams);

        recyclerExams.setLayoutManager(new LinearLayoutManager(this));

        btnAddExam = findViewById(R.id.btnAddExam);

        btnAddExam.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ExamsActivity.this,
                    AddExamActivity.class
            );
            startActivity(intent);
        });

        loadExams();
    }

    private void loadExams() {

        databaseExecutor.execute(() -> {

            List<Exam> examList = database.examDao().getAllExams();
            List<Subject> subjectList = database.subjectDao().getAllSubjects();

            runOnUiThread(() -> {

                txtExamCount.setText("All Exams (" + examList.size() + ")");

                if (examList.isEmpty()) {
                    txtNoExams.setVisibility(TextView.VISIBLE);
                    recyclerExams.setVisibility(RecyclerView.GONE);
                } else {
                    txtNoExams.setVisibility(TextView.GONE);
                    recyclerExams.setVisibility(RecyclerView.VISIBLE);
                }

                examAdapter = new ExamAdapter(
                        examList,
                        subjectList,
                        exam -> deleteExam(exam)
                );

                recyclerExams.setAdapter(examAdapter);
            });
        });
    }

    private void deleteExam(Exam exam) {

        databaseExecutor.execute(() -> {

            database.examDao().deleteExam(exam);

            runOnUiThread(() -> {
                Toast.makeText(
                        ExamsActivity.this,
                        "Exam deleted successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                loadExams();
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseExecutor != null) {
            loadExams();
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
