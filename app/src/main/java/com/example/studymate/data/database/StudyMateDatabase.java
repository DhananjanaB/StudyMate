package com.example.studymate.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.studymate.data.dao.AssignmentDao;
import com.example.studymate.data.dao.SubjectDao;
import com.example.studymate.data.dao.ExamDao;

import com.example.studymate.data.entity.Assignment;
import com.example.studymate.data.entity.Subject;
import com.example.studymate.data.entity.Exam;

@Database(
        entities = {
                Subject.class,
                Assignment.class,
                Exam.class
        },
        version = 3,
        exportSchema = false
)
public abstract class StudyMateDatabase extends RoomDatabase {

    private static StudyMateDatabase instance;

    public abstract SubjectDao subjectDao();

    public abstract AssignmentDao assignmentDao();

    public abstract ExamDao examDao();

    public static synchronized StudyMateDatabase getInstance(Context context) {

        if (instance == null) {

            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            StudyMateDatabase.class,
                            "studymate_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();

        }

        return instance;
    }
}
