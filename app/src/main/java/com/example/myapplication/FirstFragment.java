package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentFirstBinding;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private String Branch;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.submitButton.setOnClickListener(v -> {

            String name = binding.nameInput.getText().toString().trim();
            String college = binding.collegeInput.getText().toString().trim();
            String branch = binding.branchInput.getText().toString().trim();
            String course = binding.courseInput.getText().toString().trim();
            String cgpa = binding.resultText.getText().toString().trim();

            if (name.isEmpty() || college.isEmpty() ||
                    branch.isEmpty() || course.isEmpty() ||
                    cgpa.isEmpty()) {

                Toast.makeText(requireContext(),
                        "Please fill all details",
                        Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(requireContext(),
                        "Profile Saved!\nName: " + name +
                                "\nCollege: " + college +
                                "\nBranch: " + branch +
                                "\nCourse: " + course +
                                "\nCGPA: " + cgpa,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}