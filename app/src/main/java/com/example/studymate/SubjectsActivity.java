package com.example.studymate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.adapter.SubjectAdapter;
import com.example.studymate.data.database.StudyMateDatabase;
import com.example.studymate.data.entity.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SubjectsActivity extends AppCompatActivity {

    private RecyclerView recyclerSubjects;
    private TextView txtSubjectListCount;
    private Button btnAddNewSubject;

    private SubjectAdapter subjectAdapter;
    private List<Subject> subjectList;

    private StudyMateDatabase database;
    private ExecutorService databaseExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_subjects);

        recyclerSubjects = findViewById(R.id.recyclerSubjects);
        txtSubjectListCount = findViewById(R.id.txtSubjectListCount);
        btnAddNewSubject = findViewById(R.id.btnAddNewSubject);

        database = StudyMateDatabase.getInstance(
                getApplicationContext()
        );

        databaseExecutor = Executors.newSingleThreadExecutor();

        subjectList = new ArrayList<>();

        recyclerSubjects.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Initialize Subject Adapter with Delete Listener
        subjectAdapter = new SubjectAdapter(
                subjectList,
                subject -> deleteSubject(subject)
        );

        recyclerSubjects.setAdapter(subjectAdapter);

        // Add New Subject Button
        btnAddNewSubject.setOnClickListener(v -> {

            Intent intent = new Intent(
                    SubjectsActivity.this,
                    AddSubjectActivity.class
            );

            startActivity(intent);
        });

        loadSubjects();
    }

    // Load Subjects from Database
    private void loadSubjects() {

        databaseExecutor.execute(() -> {

            List<Subject> subjects =
                    database.subjectDao().getAllSubjects();

            runOnUiThread(() -> {

                subjectList.clear();
                subjectList.addAll(subjects);

                subjectAdapter.notifyDataSetChanged();

                txtSubjectListCount.setText(
                        "Your Subjects (" + subjectList.size() + ")"
                );

            });
        });
    }

    // Delete Subject from Database
    private void deleteSubject(Subject subject) {

        databaseExecutor.execute(() -> {

            database.subjectDao().deleteSubject(subject);

            runOnUiThread(() -> {

                Toast.makeText(
                        SubjectsActivity.this,
                        "Subject deleted successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                // Refresh Subjects List
                loadSubjects();

            });

        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseExecutor != null) {
            loadSubjects();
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
