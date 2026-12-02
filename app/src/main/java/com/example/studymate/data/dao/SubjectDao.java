package com.example.studymate.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studymate.data.entity.Subject;

import java.util.List;

@Dao
public interface SubjectDao {

    @Insert
    void insertSubject(Subject subject);

    @Query("SELECT * FROM subjects")
    List<Subject> getAllSubjects();

    // Get one subject using its ID
    @Query("SELECT * FROM subjects WHERE subjectId = :id")
    Subject getSubjectById(int id);

    @Update
    void updateSubject(Subject subject);

    @Delete
    void deleteSubject(Subject subject);

    @Query("SELECT COUNT(*) FROM subjects")
    int getSubjectCount();
}
