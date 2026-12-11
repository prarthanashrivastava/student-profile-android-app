package com.example.myapplication;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentFirstBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private DatabaseReference databaseReference;
    private FirebaseAuth firebaseAuth;

    // Create notification channel
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    "profile_channel",
                    "Profile Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            channel.setDescription(
                    "Notifications when a profile is saved"
            );

            NotificationManager manager =
                    (NotificationManager) requireContext()
                            .getSystemService(Context.NOTIFICATION_SERVICE);

            manager.createNotificationChannel(channel);
        }
    }

    // Show notification after successful profile saving
    private void showProfileSavedNotification() {

        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    100
            );

            return;
        }

        displayNotification();
    }

    // Display notification
    private void displayNotification() {

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        requireContext(),
                        "profile_channel"
                )
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle("Profile Saved!")
                        .setContentText(
                                "Your student profile was saved successfully."
                        )
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true);

        if (Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED) {

            NotificationManagerCompat.from(requireContext())
                    .notify(1, builder.build());
        }
    }

    // Handle notification permission result
    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults
        );

        if (requestCode == 100 &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            displayNotification();
        }
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        binding = FragmentFirstBinding.inflate(
                inflater, container, false
        );

        firebaseAuth = FirebaseAuth.getInstance();

        databaseReference = FirebaseDatabase
                .getInstance("https://studentprofileupdate-ab6be-default-rtdb.firebaseio.com/")
                .getReference("studentProfiles");

        createNotificationChannel();

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        // Login button
        binding.loginButton.setOnClickListener(v -> {

            String email = binding.emailInput.getText()
                    .toString().trim();

            String password = binding.passwordInput.getText()
                    .toString().trim();

            if (email.isEmpty() || password.isEmpty()) {

                Toast.makeText(
                        requireContext(),
                        "Enter email and password",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {

                        if (!isAdded()) return;

                        Toast.makeText(
                                requireContext(),
                                "Login successful!",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .addOnFailureListener(e -> {

                        if (!isAdded()) return;

                        Toast.makeText(
                                requireContext(),
                                "Login failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        });

        // Save Profile button
        binding.submitButton.setOnClickListener(v -> {

            if (firebaseAuth.getCurrentUser() == null) {

                Toast.makeText(
                        requireContext(),
                        "Please login first",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String name = binding.nameInput.getText()
                    .toString().trim();

            String college = binding.collegeInput.getText()
                    .toString().trim();

            String branch = binding.branchInput.getText()
                    .toString().trim();

            String course = binding.courseInput.getText()
                    .toString().trim();

            String cgpa = binding.resultText.getText()
                    .toString().trim();

            if (name.isEmpty() || college.isEmpty() ||
                    branch.isEmpty() || course.isEmpty() ||
                    cgpa.isEmpty()) {

                Toast.makeText(
                        requireContext(),
                        "Please fill all details",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Map<String, Object> profile = new HashMap<>();

            profile.put("name", name);
            profile.put("college", college);
            profile.put("branch", branch);
            profile.put("course", course);
            profile.put("cgpa", cgpa);
            profile.put(
                    "userId",
                    firebaseAuth.getCurrentUser().getUid()
            );

            String profileId = databaseReference.push().getKey();

            if (profileId == null) {

                Toast.makeText(
                        requireContext(),
                        "Unable to create profile ID",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            databaseReference.child(profileId).setValue(profile)
                    .addOnSuccessListener(unused -> {

                        if (!isAdded()) return;

                        Toast.makeText(
                                requireContext(),
                                "Profile saved successfully!",
                                Toast.LENGTH_LONG
                        ).show();

                        showProfileSavedNotification();
                    })
                    .addOnFailureListener(e -> {

                        if (!isAdded()) return;

                        Toast.makeText(
                                requireContext(),
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}