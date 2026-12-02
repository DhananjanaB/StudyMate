package com.example.studymate.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.studymate.data.entity.Assignment;

import java.util.List;

@Dao
public interface AssignmentDao {

    // Insert a new assignment
    @Insert
    void insertAssignment(Assignment assignment);

    // Get all assignments
    @Query("SELECT * FROM assignments")
    List<Assignment> getAllAssignments();

    // Get one assignment using its ID
    @Query("SELECT * FROM assignments WHERE assignmentId = :id")
    Assignment getAssignmentById(int id);

    // Get assignments related to a subject
    @Query("SELECT * FROM assignments WHERE subjectId = :subjectId")
    List<Assignment> getAssignmentsBySubject(int subjectId);

    // Update an assignment
    @Update
    void updateAssignment(Assignment assignment);

    // Delete an assignment
    @Delete
    void deleteAssignment(Assignment assignment);

    // Get pending assignments
    @Query("SELECT * FROM assignments WHERE isCompleted = 0")
    List<Assignment> getPendingAssignments();

    // Get completed assignments
    @Query("SELECT * FROM assignments WHERE isCompleted = 1")
    List<Assignment> getCompletedAssignments();

    // Get pending assignment count
    @Query("SELECT COUNT(*) FROM assignments WHERE isCompleted = 0")
    int getPendingAssignmentCount();

}
