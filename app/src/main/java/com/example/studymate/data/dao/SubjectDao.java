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

    // Insert a new subject
    @Insert
    void insertSubject(Subject subject);

    // Get all subjects
    @Query("SELECT * FROM subjects")
    List<Subject> getAllSubjects();

    // Update an existing subject
    @Update
    void updateSubject(Subject subject);

    // Delete a subject
    @Delete
    void deleteSubject(Subject subject);

    // Get total subject count
    @Query("SELECT COUNT(*) FROM subjects")
    int getSubjectCount();
}
