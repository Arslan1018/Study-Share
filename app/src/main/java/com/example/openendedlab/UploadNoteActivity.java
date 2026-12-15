package com.example.openendedlab;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class UploadNoteActivity extends AppCompatActivity {

    private TextInputEditText etNoteTitle, etDescription;
    private Spinner spinnerSubject, spinnerSemester;
    private MaterialCardView cardSelectPdf;
    private TextView tvSelectedFileName, tvSelectedFileSize;
    private MaterialButton btnSubmitUpload;
    private ImageButton btnBack;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private Uri selectedPdfUri = null;
    private String selectedFileName = "";
    private String selectedFileSize = "";

    private final ActivityResultLauncher<String> pdfPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedPdfUri = uri;
                    extractFileInfo(uri);
                    tvSelectedFileName.setText(selectedFileName);
                    tvSelectedFileSize.setText(selectedFileSize);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_note);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupSpinners();
    }

    private void initViews() {
        etNoteTitle = findViewById(R.id.etNoteTitle);
        etDescription = findViewById(R.id.etDescription);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        cardSelectPdf = findViewById(R.id.cardSelectPdf);
        tvSelectedFileName = findViewById(R.id.tvSelectedFileName);
        tvSelectedFileSize = findViewById(R.id.tvSelectedFileSize);
        btnSubmitUpload = findViewById(R.id.btnSubmitUpload);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        cardSelectPdf.setOnClickListener(v -> pdfPickerLauncher.launch("application/pdf"));
        btnSubmitUpload.setOnClickListener(v -> attemptUpload());
    }

    private void setupSpinners() {
        String[] subjects = {"Programming", "Database", "Networks", "Operating Systems", "Mathematics", "Software Engineering"};
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, subjects);
        spinnerSubject.setAdapter(subjectAdapter);

        String[] semesters = {"Semester 1", "Semester 2", "Semester 3", "Semester 4", "Semester 5", "Semester 6", "Semester 7", "Semester 8"};
        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, semesters);
        spinnerSemester.setAdapter(semesterAdapter);
    }

    private void extractFileInfo(Uri uri) {
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);

            if (nameIndex != -1) {
                selectedFileName = cursor.getString(nameIndex);
            }
            if (sizeIndex != -1) {
                long sizeBytes = cursor.getLong(sizeIndex);
                selectedFileSize = String.format("%.2f MB", sizeBytes / (1024.0 * 1024.0));
            }
            cursor.close();
        }
        if (TextUtils.isEmpty(selectedFileName)) {
            selectedFileName = "document.pdf";
        }
    }

    private void attemptUpload() {
        String title = etNoteTitle.getText() != null ? etNoteTitle.getText().toString().trim() : "";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String subject = spinnerSubject.getSelectedItem() != null ? spinnerSubject.getSelectedItem().toString() : "Programming";
        int semester = spinnerSemester.getSelectedItemPosition() + 1;

        if (TextUtils.isEmpty(title)) {
            etNoteTitle.setError("Note title is required");
            etNoteTitle.requestFocus();
            return;
        }

        String savedFileUriString = "";
        if (selectedPdfUri != null) {
            savedFileUriString = copyPdfToInternalStorage(selectedPdfUri, selectedFileName);
        } else {
            selectedFileName = title.replaceAll("\\s+", "_") + ".pdf";
            selectedFileSize = "1.5 MB";
        }

        int uploaderId = sessionManager.getUserId();
        String uploaderName = sessionManager.getUserName();

        long noteId = databaseHelper.insertNote(title, subject, semester, description,
                savedFileUriString, selectedFileName, selectedFileSize, uploaderId, uploaderName);

        if (noteId != -1) {
            NotificationHelper.sendUploadNotification(this, title);
            Toast.makeText(this, "Note published successfully!", Toast.LENGTH_LONG).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to publish note. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private String copyPdfToInternalStorage(Uri uri, String fileName) {
        try {
            File pdfDir = new File(getFilesDir(), "pdfs");
            if (!pdfDir.exists()) {
                pdfDir.mkdirs();
            }
            File destinationFile = new File(pdfDir, System.currentTimeMillis() + "_" + fileName);
            InputStream is = getContentResolver().openInputStream(uri);
            FileOutputStream fos = new FileOutputStream(destinationFile);

            byte[] buffer = new byte[4096];
            int read;
            if (is != null) {
                while ((read = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, read);
                }
                is.close();
            }
            fos.flush();
            fos.close();
            return Uri.fromFile(destinationFile).toString();
        } catch (Exception e) {
            e.printStackTrace();
            return uri.toString();
        }
    }
}