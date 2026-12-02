package com.example.studymate.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studymate.R;
import com.example.studymate.data.entity.Exam;
import com.example.studymate.data.entity.Subject;

import java.util.List;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    private List<Exam> examList;
    private List<Subject> subjectList;
    private OnDeleteClickListener deleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Exam exam);
    }

    public ExamAdapter(
            List<Exam> examList,
            List<Subject> subjectList,
            OnDeleteClickListener deleteClickListener
    ) {
        this.examList = examList;
        this.subjectList = subjectList;
        this.deleteClickListener = deleteClickListener;
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exam, parent, false);

        return new ExamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ExamViewHolder holder,
            int position
    ) {
        Exam exam = examList.get(position);

        holder.txtExamName.setText(exam.getExamName());
        holder.txtExamDate.setText("Date: " + exam.getExamDate());
        holder.txtExamTime.setText("Time: " + exam.getExamTime());

        String subjectName = "Unknown Subject";

        for (Subject subject : subjectList) {
            if (subject.getSubjectId() == exam.getSubjectId()) {
                subjectName = subject.getSubjectName();
                break;
            }
        }

        holder.txtExamSubject.setText("Subject: " + subjectName);

        String description = exam.getDescription();

        if (description == null || description.trim().isEmpty()) {
            holder.txtExamDescription.setVisibility(View.GONE);
        } else {
            holder.txtExamDescription.setVisibility(View.VISIBLE);
            holder.txtExamDescription.setText(description);
        }

        holder.btnDeleteExam.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onDeleteClick(exam);
            }
        });
    }

    @Override
    public int getItemCount() {
        return examList.size();
    }

    public static class ExamViewHolder extends RecyclerView.ViewHolder {

        TextView txtExamName;
        TextView txtExamSubject;
        TextView txtExamDate;
        TextView txtExamTime;
        TextView txtExamDescription;
        Button btnDeleteExam;

        public ExamViewHolder(@NonNull View itemView) {
            super(itemView);

            txtExamName = itemView.findViewById(R.id.txtExamName);
            txtExamSubject = itemView.findViewById(R.id.txtExamSubject);
            txtExamDate = itemView.findViewById(R.id.txtExamDate);
            txtExamTime = itemView.findViewById(R.id.txtExamTime);
            txtExamDescription = itemView.findViewById(R.id.txtExamDescription);
            btnDeleteExam = itemView.findViewById(R.id.btnDeleteExam);
        }
    }
}
