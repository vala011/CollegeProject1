package com.example.collegeproject1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudentAttendanceAdapter extends RecyclerView.Adapter<StudentAttendanceAdapter.ViewHolder> {

    private List<StudentAttendance> studentList;
    private OnAttendanceChangeListener listener;

    public interface OnAttendanceChangeListener {
        void onChange();
    }

    public StudentAttendanceAdapter(List<StudentAttendance> studentList, OnAttendanceChangeListener listener) {
        this.studentList = studentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentAttendance student = studentList.get(position);
        holder.tvName.setText(student.getName());
        holder.tvRollNo.setText("Roll No: " + student.getRollNo());
        
        holder.cbPresent.setOnCheckedChangeListener(null);
        holder.cbAbsent.setOnCheckedChangeListener(null);
        
        holder.cbPresent.setChecked(student.isPresent());
        holder.cbAbsent.setChecked(!student.isPresent());

        holder.cbPresent.setOnClickListener(v -> {
            student.setPresent(true);
            holder.cbAbsent.setChecked(false);
            if (listener != null) listener.onChange();
        });

        holder.cbAbsent.setOnClickListener(v -> {
            student.setPresent(false);
            holder.cbPresent.setChecked(false);
            if (listener != null) listener.onChange();
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRollNo;
        CheckBox cbPresent, cbAbsent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvRollNo = itemView.findViewById(R.id.tvRollNo);
            cbPresent = itemView.findViewById(R.id.cbPresent);
            cbAbsent = itemView.findViewById(R.id.cbAbsent);
        }
    }

    public static class StudentAttendance {
        private String name;
        private String rollNo;
        private boolean isPresent = true;

        public StudentAttendance(String name, String rollNo) {
            this.name = name;
            this.rollNo = rollNo;
        }

        public String getName() { return name; }
        public String getRollNo() { return rollNo; }
        public boolean isPresent() { return isPresent; }
        public void setPresent(boolean present) { isPresent = present; }
    }
}