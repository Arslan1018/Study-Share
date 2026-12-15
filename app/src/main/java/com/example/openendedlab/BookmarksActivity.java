package com.example.openendedlab;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookmarksActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private ImageButton btnBack;
    private RecyclerView rvBookmarkedNotes;
    private TextView tvEmptyBookmarks;

    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private NoteAdapter noteAdapter;
    private List<Note> bookmarkedNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmarks);

        sessionManager = new SessionManager(this);
        firebaseHelper = new FirebaseHelper();

        btnBack = findViewById(R.id.btnBack);
        rvBookmarkedNotes = findViewById(R.id.rvBookmarkedNotes);
        tvEmptyBookmarks = findViewById(R.id.tvEmptyBookmarks);

        btnBack.setOnClickListener(v -> finish());

        bookmarkedNotes = new ArrayList<>();
        noteAdapter = new NoteAdapter(bookmarkedNotes, this);
        rvBookmarkedNotes.setLayoutManager(new LinearLayoutManager(this));
        rvBookmarkedNotes.setAdapter(noteAdapter);

        loadBookmarks();
    }

    private void loadBookmarks() {
        String userId = sessionManager.getUserId();
        firebaseHelper.getBookmarkedNotes(userId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> notes) {
                bookmarkedNotes = notes;
                noteAdapter.updateList(bookmarkedNotes);

                if (bookmarkedNotes.isEmpty()) {
                    tvEmptyBookmarks.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyBookmarks.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String errorMessage) {
                tvEmptyBookmarks.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(this, NoteDetailsActivity.class);
        intent.putExtra(NoteDetailsActivity.EXTRA_NOTE_ID, note.getId());
        startActivity(intent);
    }

    @Override
    public void onBookmarkClick(Note note, int position) {
        String userId = sessionManager.getUserId();
        firebaseHelper.toggleBookmark(userId, note.getId(), new FirebaseHelper.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isBookmarked) {
                Toast.makeText(BookmarksActivity.this, "Bookmark removed", Toast.LENGTH_SHORT).show();
                loadBookmarks();
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(BookmarksActivity.this, "Failed to remove bookmark", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookmarks();
    }
}
