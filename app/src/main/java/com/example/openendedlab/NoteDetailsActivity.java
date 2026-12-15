package com.example.openendedlab;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.List;
import java.util.Locale;

public class NoteDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_NOTE_ID = "extra_note_id";

    private TextView tvDetailTitle, tvDetailUploader, tvDetailSubject, tvDetailSemester, tvDetailDescription, tvDetailAvgRating;
    private RatingBar ratingBarUser;
    private ImageButton btnBack, btnBookmarkDetail;
    private MaterialButton btnOpenPdf, btnDeleteNote;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private Note currentNote;
    private int noteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_details);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        noteId = getIntent().getIntExtra(EXTRA_NOTE_ID, -1);
        if (noteId == -1) {
            Toast.makeText(this, "Invalid Note ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadNoteDetails();
    }

    private void initViews() {
        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailUploader = findViewById(R.id.tvDetailUploader);
        tvDetailSubject = findViewById(R.id.tvDetailSubject);
        tvDetailSemester = findViewById(R.id.tvDetailSemester);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailAvgRating = findViewById(R.id.tvDetailAvgRating);
        ratingBarUser = findViewById(R.id.ratingBarUser);
        btnBack = findViewById(R.id.btnBack);
        btnBookmarkDetail = findViewById(R.id.btnBookmarkDetail);
        btnOpenPdf = findViewById(R.id.btnOpenPdf);
        btnDeleteNote = findViewById(R.id.btnDeleteNote);

        btnBack.setOnClickListener(v -> finish());
        btnBookmarkDetail.setOnClickListener(v -> toggleBookmark());
        btnOpenPdf.setOnClickListener(v -> openPdfDocument());
        btnDeleteNote.setOnClickListener(v -> confirmDeleteNote());

        if (sessionManager.isAdmin()) {
            btnDeleteNote.setVisibility(View.VISIBLE);
        } else {
            btnDeleteNote.setVisibility(View.GONE);
        }
    }

    private void loadNoteDetails() {
        int currentUserId = sessionManager.getUserId();
        List<Note> allNotes = databaseHelper.getAllNotes(currentUserId);
        for (Note n : allNotes) {
            if (n.getId() == noteId) {
                currentNote = n;
                break;
            }
        }

        if (currentNote == null) {
            Toast.makeText(this, "Note not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailTitle.setText(currentNote.getTitle());
        tvDetailUploader.setText("Uploaded by " + currentNote.getUploaderName() + " • " + currentNote.getCreatedAt());
        tvDetailSubject.setText(currentNote.getSubject());
        tvDetailSemester.setText("Semester " + currentNote.getSemester());
        
        String desc = currentNote.getDescription();
        tvDetailDescription.setText(desc != null && !desc.trim().isEmpty() ? desc : "No description provided.");

        updateRatingDisplay();
        updateBookmarkIcon();

        // Load existing user rating
        float userRating = databaseHelper.getUserRating(currentUserId, noteId);
        ratingBarUser.setRating(userRating);

        ratingBarUser.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            if (fromUser && rating > 0) {
                boolean success = databaseHelper.addOrUpdateRating(currentUserId, noteId, rating);
                if (success) {
                    Toast.makeText(NoteDetailsActivity.this, "Rating updated: " + rating + " stars", Toast.LENGTH_SHORT).show();
                    loadNoteDetails(); // Refresh rating averages
                }
            }
        });
    }

    private void updateRatingDisplay() {
        float avg = currentNote.getAverageRating();
        int count = currentNote.getRatingCount();
        tvDetailAvgRating.setText(String.format(Locale.getDefault(), "Average Rating: %.1f (%d ratings)", avg, count));
    }

    private void updateBookmarkIcon() {
        if (currentNote.isBookmarked()) {
            btnBookmarkDetail.setImageResource(R.drawable.ic_bookmark_filled);
        } else {
            btnBookmarkDetail.setImageResource(R.drawable.ic_bookmark);
        }
    }

    private void toggleBookmark() {
        int userId = sessionManager.getUserId();
        boolean isBookmarked = databaseHelper.toggleBookmark(userId, currentNote.getId());
        currentNote.setBookmarked(isBookmarked);
        updateBookmarkIcon();

        String msg = isBookmarked ? "Added to bookmarks" : "Removed from bookmarks";
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void openPdfDocument() {
        String uriStr = currentNote.getFileUri();
        if (uriStr != null && !uriStr.trim().isEmpty()) {
            try {
                Uri pdfUri = Uri.parse(uriStr);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                
                if ("file".equalsIgnoreCase(pdfUri.getScheme())) {
                    File file = new File(pdfUri.getPath());
                    pdfUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
                }
                
                intent.setDataAndType(pdfUri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(intent, "Open PDF with"));
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Demo fallback for sample notes without local files
        Toast.makeText(this, "Opening PDF: " + currentNote.getFileName() + "\n(Sample Document)", Toast.LENGTH_LONG).show();
    }

    private void confirmDeleteNote() {
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Only Administrators can delete notes", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to permanently delete '" + currentNote.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean success = databaseHelper.deleteNote(currentNote.getId());
                    if (success) {
                        Toast.makeText(NoteDetailsActivity.this, "Note deleted successfully", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(NoteDetailsActivity.this, "Failed to delete note", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}