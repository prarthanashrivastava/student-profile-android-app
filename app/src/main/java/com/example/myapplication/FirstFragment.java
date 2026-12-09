package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentFirstBinding;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private DatabaseReference databaseReference;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);
        databaseReference = FirebaseDatabase.getInstance().getReference("studentProfiles");
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        databaseReference = FirebaseDatabase
                .getInstance("https://studentprofileupdate-ab6be-default-rtdb.firebaseio.com/")
                .getReference("StudentProfiles");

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

                Map<String, Object> profile = new HashMap<>();
                profile.put("name", name);
                profile.put("college", college);
                profile.put("branch", branch);
                profile.put("course", course);
                profile.put("cgpa", cgpa);

                String profileId = databaseReference.push().getKey();

                if (profileId == null) {
                    Toast.makeText(requireContext(),
                            "Unable to create profile ID",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                databaseReference.child(profileId).setValue(profile)
                        .addOnSuccessListener(unused -> {
                            if (!isAdded()) return;

                            Toast.makeText(requireContext(),
                                    "Profile saved successfully to Firebase!",
                                    Toast.LENGTH_LONG).show();
                        })
                        .addOnFailureListener(e -> {
                            if (!isAdded()) return;

                            Toast.makeText(requireContext(),
                                    "Error: " + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}