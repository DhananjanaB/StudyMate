package com.example.studymate.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "assignments")
public class Assignment {

    @PrimaryKey(autoGenerate = true)
    private int assignmentId;

    private String assignmentTitle;

    private String description;

    private int subjectId;

    private String dueDate;

    private String dueTime;

    private boolean isCompleted;

    public Assignment(
            String assignmentTitle,
            String description,
            int subjectId,
            String dueDate,
            String dueTime
    ) {
        this.assignmentTitle = assignmentTitle;
        this.description = description;
        this.subjectId = subjectId;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.isCompleted = false;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(int assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getDueTime() {
        return dueTime;
    }

    public void setDueTime(String dueTime) {
        this.dueTime = dueTime;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}
