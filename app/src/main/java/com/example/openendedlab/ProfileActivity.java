package com.example.openendedlab;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileEmail, tvProfileRole, tvCountUploaded, tvCountBookmarked;
    private RadioGroup rgThemeMode;
    private RadioButton rbLightMode, rbDarkMode, rbSystemMode;
    private MaterialButton btnAdminDashboard, btnProfileLogout;
    private ImageButton btnBack;

    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        firebaseHelper = new FirebaseHelper();

        initViews();
        loadUserProfile();
        setupThemeOptions();
    }

    private void initViews() {
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileRole = findViewById(R.id.tvProfileRole);
        tvCountUploaded = findViewById(R.id.tvCountUploaded);
        tvCountBookmarked = findViewById(R.id.tvCountBookmarked);

        rgThemeMode = findViewById(R.id.rgThemeMode);
        rbLightMode = findViewById(R.id.rbLightMode);
        rbDarkMode = findViewById(R.id.rbDarkMode);
        rbSystemMode = findViewById(R.id.rbSystemMode);

        btnAdminDashboard = findViewById(R.id.btnAdminDashboard);
        btnProfileLogout = findViewById(R.id.btnProfileLogout);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnProfileLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        if (sessionManager.isAdmin()) {
            btnAdminDashboard.setVisibility(View.VISIBLE);
            btnAdminDashboard.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, AdminDashboardActivity.class)));
        } else {
            btnAdminDashboard.setVisibility(View.GONE);
        }
    }

    private void loadUserProfile() {
        tvProfileName.setText(sessionManager.getUserName());
        tvProfileEmail.setText(sessionManager.getUserEmail());
        tvProfileRole.setText(sessionManager.getUserRole());

        String userId = sessionManager.getUserId();
        firebaseHelper.getAllNotes(userId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> allNotes) {
                int uploadedCount = 0;
                for (Note n : allNotes) {
                    if (userId.equals(n.getUploadedById())) {
                        uploadedCount++;
                    }
                }
                tvCountUploaded.setText(String.valueOf(uploadedCount));
            }

            @Override
            public void onError(String errorMessage) {}
        });

        firebaseHelper.getBookmarkedNotes(userId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> bookmarked) {
                tvCountBookmarked.setText(String.valueOf(bookmarked.size()));
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    private void setupThemeOptions() {
        int currentTheme = sessionManager.getThemeMode();
        if (currentTheme == SessionManager.THEME_MODE_LIGHT) {
            rbLightMode.setChecked(true);
        } else if (currentTheme == SessionManager.THEME_MODE_DARK) {
            rbDarkMode.setChecked(true);
        } else {
            rbSystemMode.setChecked(true);
        }

        rgThemeMode.setOnCheckedChangeListener((group, checkedId) -> {
            int newTheme = SessionManager.THEME_MODE_SYSTEM;
            if (checkedId == R.id.rbLightMode) {
                newTheme = SessionManager.THEME_MODE_LIGHT;
            } else if (checkedId == R.id.rbDarkMode) {
                newTheme = SessionManager.THEME_MODE_DARK;
            }
            sessionManager.setThemeMode(newTheme);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProfile();
    }
}
