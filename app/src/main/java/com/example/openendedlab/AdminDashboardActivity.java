package com.example.openendedlab;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private ImageButton btnBack;
    private TextView tvAdminStatUsers, tvAdminStatNotes, tvAdminStatBookmarks;
    private RecyclerView rvAdminNotes;

    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private NoteAdapter noteAdapter;
    private List<Note> noteList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Access Denied: Administrator role required.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);
        firebaseHelper = new FirebaseHelper();

        initViews();
        loadAdminStats();
        loadAdminNotes();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvAdminStatUsers = findViewById(R.id.tvAdminStatUsers);
        tvAdminStatNotes = findViewById(R.id.tvAdminStatNotes);
        tvAdminStatBookmarks = findViewById(R.id.tvAdminStatBookmarks);
        rvAdminNotes = findViewById(R.id.rvAdminNotes);

        btnBack.setOnClickListener(v -> finish());

        noteList = new ArrayList<>();
        noteAdapter = new NoteAdapter(noteList, this);
        rvAdminNotes.setLayoutManager(new LinearLayoutManager(this));
        rvAdminNotes.setAdapter(noteAdapter);
    }

    private void loadAdminStats() {
        firebaseHelper.getAdminStats(new FirebaseHelper.AdminStatsCallback() {
            @Override
            public void onSuccess(int usersCount, int notesCount, int bookmarksCount) {
                tvAdminStatUsers.setText("Users: " + usersCount);
                tvAdminStatNotes.setText("Notes: " + notesCount);
                tvAdminStatBookmarks.setText("Bookmarks: " + bookmarksCount);
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    private void loadAdminNotes() {
        String userId = sessionManager.getUserId();
        firebaseHelper.getAllNotes(userId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> notes) {
                noteList = notes;
                noteAdapter.updateList(noteList);
            }

            @Override
            public void onError(String errorMessage) {}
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
                note.setBookmarked(isBookmarked);
                noteAdapter.notifyItemChanged(position);
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isAdmin()) {
            loadAdminStats();
            loadAdminNotes();
        }
    }
}
