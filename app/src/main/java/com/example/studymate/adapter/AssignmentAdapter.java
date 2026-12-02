
package com.example.studymate.adapter;

import android.app.AlertDialog;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.R;
import com.example.studymate.data.entity.Assignment;
import com.example.studymate.data.entity.Subject;

import java.util.List;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder> {

    private List<Assignment> assignmentList;
    private List<Subject> subjectList;

    public interface OnAssignmentActionListener {

        void onCompleteAssignment(Assignment assignment);

        void onDeleteAssignment(Assignment assignment);
    }

    private OnAssignmentActionListener actionListener;

    public AssignmentAdapter(
            List<Assignment> assignmentList,
            List<Subject> subjectList,
            OnAssignmentActionListener actionListener) {

        this.assignmentList = assignmentList;
        this.subjectList = subjectList;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assignment, parent, false);

        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull AssignmentViewHolder holder,
            int position) {

        Assignment assignment = assignmentList.get(position);

        // Assignment Title
        holder.txtAssignmentTitle.setText(
                assignment.getAssignmentTitle()
        );

        // Find Subject Name
        String subjectName = "Unknown Subject";

        for (Subject subject : subjectList) {

            if (subject.getSubjectId() == assignment.getSubjectId()) {

                subjectName = subject.getSubjectName();

                break;
            }
        }

        holder.txtAssignmentSubject.setText(
                "Subject: " + subjectName
        );

        // Due Date
        holder.txtAssignmentDueDate.setText(
                "Due Date: " + assignment.getDueDate()
        );

        // Due Time
        holder.txtAssignmentDueTime.setText(
                "Due Time: " + assignment.getDueTime()
        );

        // Completion Status
        holder.checkAssignmentCompleted.setOnCheckedChangeListener(null);

        holder.checkAssignmentCompleted.setChecked(
                assignment.isCompleted()
        );

        if (assignment.isCompleted()) {

            holder.txtAssignmentStatus.setText("Completed");

            holder.txtAssignmentStatus.setTextColor(
                    Color.parseColor("#2E7D32")
            );

            holder.txtAssignmentStatus.setBackgroundColor(
                    Color.parseColor("#E8F5E9")
            );

        } else {

            holder.txtAssignmentStatus.setText("Pending");

            holder.txtAssignmentStatus.setTextColor(
                    Color.parseColor("#EF6C00")
            );

            holder.txtAssignmentStatus.setBackgroundColor(
                    Color.parseColor("#FFF3E0")
            );

        }

        // Checkbox Listener
        holder.checkAssignmentCompleted.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    assignment.setCompleted(isChecked);

                    if (actionListener != null) {
                        actionListener.onCompleteAssignment(assignment);
                    }

                }
        );

        // Delete Assignment
        holder.btnDeleteAssignment.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Assignment")
                    .setMessage(
                            "Are you sure you want to delete "
                                    + assignment.getAssignmentTitle() + "?"
                    )
                    .setPositiveButton("Delete", (dialog, which) -> {

                        if (actionListener != null) {
                            actionListener.onDeleteAssignment(assignment);
                        }

                    })
                    .setNegativeButton("Cancel", (dialog, which) -> {
                        dialog.dismiss();
                    })
                    .show();

        });

    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    public static class AssignmentViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtAssignmentTitle;
        TextView txtAssignmentStatus;
        TextView txtAssignmentSubject;
        TextView txtAssignmentDueDate;
        TextView txtAssignmentDueTime;

        CheckBox checkAssignmentCompleted;

        Button btnDeleteAssignment;

        public AssignmentViewHolder(@NonNull View itemView) {

            super(itemView);

            txtAssignmentTitle = itemView.findViewById(
                    R.id.txtAssignmentTitle
            );

            txtAssignmentStatus = itemView.findViewById(
                    R.id.txtAssignmentStatus
            );

            txtAssignmentSubject = itemView.findViewById(
                    R.id.txtAssignmentSubject
            );

            txtAssignmentDueDate = itemView.findViewById(
                    R.id.txtAssignmentDueDate
            );

            txtAssignmentDueTime = itemView.findViewById(
                    R.id.txtAssignmentDueTime
            );

            checkAssignmentCompleted = itemView.findViewById(
                    R.id.checkAssignmentCompleted
            );

            btnDeleteAssignment = itemView.findViewById(
                    R.id.btnDeleteAssignment
            );

        }
    }
}
