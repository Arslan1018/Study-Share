package com.example.openendedlab;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private ImageButton btnBack;
    private TextView tvAdminStatUsers, tvAdminStatNotes, tvAdminStatBookmarks;
    private RecyclerView rvAdminNotes;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private NoteAdapter noteAdapter;
    private List<Note> noteList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // Strict Role-based check in Java code
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Access Denied: Administrator role required.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);
        databaseHelper = new DatabaseHelper(this);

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
        rvAdminNotes.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadAdminStats() {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        long usersCount = 0;
        Cursor cUsers = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USERS, null);
        if (cUsers != null && cUsers.moveToFirst()) {
            usersCount = cUsers.getLong(0);
            cUsers.close();
        }

        long notesCount = 0;
        Cursor cNotes = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_NOTES, null);
        if (cNotes != null && cNotes.moveToFirst()) {
            notesCount = cNotes.getLong(0);
            cNotes.close();
        }

        long bmCount = 0;
        Cursor cBm = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_BOOKMARKS, null);
        if (cBm != null && cBm.moveToFirst()) {
            bmCount = cBm.getLong(0);
            cBm.close();
        }

        tvAdminStatUsers.setText("Users: " + usersCount);
        tvAdminStatNotes.setText("Notes: " + notesCount);
        tvAdminStatBookmarks.setText("Bookmarks: " + bmCount);
    }

    private void loadAdminNotes() {
        int userId = sessionManager.getUserId();
        noteList = databaseHelper.getAllNotes(userId);
        noteAdapter = new NoteAdapter(noteList, this);
        rvAdminNotes.setAdapter(noteAdapter);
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
        boolean isBookmarked = databaseHelper.toggleBookmark(userId, note.getId());
        note.setBookmarked(isBookmarked);
        noteAdapter.notifyItemChanged(position);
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