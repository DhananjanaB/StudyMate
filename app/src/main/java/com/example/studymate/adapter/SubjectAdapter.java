package com.example.studymate.adapter;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.EditSubjectActivity;
import com.example.studymate.R;
import com.example.studymate.data.entity.Subject;

import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {

    private List<Subject> subjectList;

    // Interface for deleting a subject
    public interface OnSubjectDeleteListener {
        void onDeleteSubject(Subject subject);
    }

    private OnSubjectDeleteListener deleteListener;

    public SubjectAdapter(
            List<Subject> subjectList,
            OnSubjectDeleteListener deleteListener) {

        this.subjectList = subjectList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);

        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {

        Subject subject = subjectList.get(position);

        holder.txtSubjectName.setText(subject.getSubjectName());

        if (subject.getLecturerName() == null ||
                subject.getLecturerName().trim().isEmpty()) {

            holder.txtLecturerName.setText("Lecturer not added");

        } else {

            holder.txtLecturerName.setText(
                    "Lecturer: " + subject.getLecturerName()
            );
        }

        String colorName = subject.getSubjectColor();

        int color;

        switch (colorName) {

            case "Blue":
                color = Color.parseColor("#64B5F6");
                break;

            case "Green":
                color = Color.parseColor("#81C784");
                break;

            case "Orange":
                color = Color.parseColor("#FFB74D");
                break;

            case "Pink":
                color = Color.parseColor("#F06292");
                break;

            case "Purple":
            default:
                color = Color.parseColor("#A78BFA");
                break;
        }

        holder.viewSubjectColor.setBackgroundColor(color);

        // Open Edit Subject Screen
        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    EditSubjectActivity.class
            );

            intent.putExtra("subjectId", subject.getSubjectId());

            v.getContext().startActivity(intent);

        });

        // Delete Subject Button
        holder.btnDeleteSubject.setOnClickListener(v -> {

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Subject")
                    .setMessage(
                            "Are you sure you want to delete "
                                    + subject.getSubjectName() + "?"
                    )
                    .setPositiveButton("Delete", (dialog, which) -> {

                        if (deleteListener != null) {
                            deleteListener.onDeleteSubject(subject);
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
        return subjectList.size();
    }

    public static class SubjectViewHolder extends RecyclerView.ViewHolder {

        TextView txtSubjectName;
        TextView txtLecturerName;

        View viewSubjectColor;

        Button btnDeleteSubject;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);

            txtSubjectName = itemView.findViewById(R.id.txtSubjectName);
            txtLecturerName = itemView.findViewById(R.id.txtLecturerName);

            viewSubjectColor = itemView.findViewById(R.id.viewSubjectColor);

            btnDeleteSubject = itemView.findViewById(R.id.btnDeleteSubject);
        }
    }
}
