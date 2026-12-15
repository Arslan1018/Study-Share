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

    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private Note currentNote;
    private String noteId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_details);

        sessionManager = new SessionManager(this);
        firebaseHelper = new FirebaseHelper();

        noteId = getIntent().getStringExtra(EXTRA_NOTE_ID);
        if (noteId == null || noteId.isEmpty()) {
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
        String currentUserId = sessionManager.getUserId();
        firebaseHelper.getAllNotes(currentUserId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> allNotes) {
                for (Note n : allNotes) {
                    if (n.getId().equals(noteId)) {
                        currentNote = n;
                        break;
                    }
                }

                if (currentNote == null) {
                    Toast.makeText(NoteDetailsActivity.this, "Note not found", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                tvDetailTitle.setText(currentNote.getTitle());
                tvDetailUploader.setText("Uploaded by " + currentNote.getUploaderName() + " • " + currentNote.getCreatedAt());
                tvDetailSubject.setText(currentNote.getSubject());
                tvDetailSemester.setText("Semester " + currentNote.getSemester());

                String desc = currentNote.getDescription();
                String richContent = SamplePdfGenerator.getContentForNote(currentNote);
                if (desc != null && !desc.trim().isEmpty()) {
                    tvDetailDescription.setText(desc + "\n\n" + richContent);
                } else {
                    tvDetailDescription.setText(richContent);
                }

                updateRatingDisplay();
                updateBookmarkIcon();

                // Load existing user rating
                firebaseHelper.getUserRating(currentUserId, noteId, new FirebaseHelper.DataCallback<Float>() {
                    @Override
                    public void onSuccess(Float userRating) {
                        ratingBarUser.setRating(userRating != null ? userRating : 0.0f);
                    }

                    @Override
                    public void onError(String errorMessage) {}
                });

                ratingBarUser.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
                    if (fromUser && rating > 0) {
                        firebaseHelper.addOrUpdateRating(currentUserId, noteId, rating, new FirebaseHelper.DataCallback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean success) {
                                Toast.makeText(NoteDetailsActivity.this, "Rating updated: " + rating + " stars", Toast.LENGTH_SHORT).show();
                                loadNoteDetails(); // Refresh rating averages
                            }

                            @Override
                            public void onError(String errorMessage) {
                                Toast.makeText(NoteDetailsActivity.this, "Rating failed: " + errorMessage, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(NoteDetailsActivity.this, "Failed to load details: " + errorMessage, Toast.LENGTH_SHORT).show();
                finish();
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
        if (currentNote == null) return;
        String userId = sessionManager.getUserId();
        firebaseHelper.toggleBookmark(userId, currentNote.getId(), new FirebaseHelper.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isBookmarked) {
                currentNote.setBookmarked(isBookmarked);
                updateBookmarkIcon();

                String msg = isBookmarked ? "Added to bookmarks" : "Removed from bookmarks";
                Toast.makeText(NoteDetailsActivity.this, msg, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(NoteDetailsActivity.this, "Bookmark error: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openPdfDocument() {
        if (currentNote == null) return;

        Uri generatedPdfUri = SamplePdfGenerator.getOrGeneratePdfUri(this, currentNote);
        if (generatedPdfUri != null) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(generatedPdfUri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(intent, "Open PDF with"));
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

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

        Toast.makeText(this, "Opening PDF: " + currentNote.getFileName(), Toast.LENGTH_LONG).show();
    }

    private void confirmDeleteNote() {
        if (!sessionManager.isAdmin() || currentNote == null) {
            Toast.makeText(this, "Only Administrators can delete notes", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to permanently delete '" + currentNote.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    firebaseHelper.deleteNote(currentNote.getId(), new FirebaseHelper.DataCallback<Boolean>() {
                        @Override
                        public void onSuccess(Boolean success) {
                            Toast.makeText(NoteDetailsActivity.this, "Note deleted successfully", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Toast.makeText(NoteDetailsActivity.this, "Failed to delete note: " + errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
