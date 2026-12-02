package com.example.studymate.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studymate.data.entity.Exam;

import java.util.List;

@Dao
public interface ExamDao {

    @Insert
    void insertExam(Exam exam);

    @Query("SELECT * FROM exams")
    List<Exam> getAllExams();

    @Query("SELECT * FROM exams WHERE examId = :id")
    Exam getExamById(int id);

    @Query("SELECT * FROM exams WHERE subjectId = :subjectId")
    List<Exam> getExamsBySubject(int subjectId);

    @Update
    void updateExam(Exam exam);

    @Delete
    void deleteExam(Exam exam);

    @Query("SELECT * FROM exams ORDER BY examDate ASC")
    List<Exam> getUpcomingExams();

}
