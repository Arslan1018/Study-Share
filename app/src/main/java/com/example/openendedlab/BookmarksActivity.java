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

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private NoteAdapter noteAdapter;
    private List<Note> bookmarkedNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmarks);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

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
        int userId = sessionManager.getUserId();
        bookmarkedNotes = databaseHelper.getBookmarkedNotes(userId);
        noteAdapter.updateList(bookmarkedNotes);

        if (bookmarkedNotes.isEmpty()) {
            tvEmptyBookmarks.setVisibility(View.VISIBLE);
        } else {
            tvEmptyBookmarks.setVisibility(View.GONE);
        }
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(this, NoteDetailsActivity.class);
        intent.putExtra(NoteDetailsActivity.EXTRA_NOTE_ID, note.getId());
        startActivity(intent);
    }

    @Override
    public void onBookmarkClick(Note note, int position) {
        int userId = sessionManager.getUserId();
        databaseHelper.toggleBookmark(userId, note.getId());
        Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show();
        loadBookmarks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookmarks();
    }
}