package com.example.openendedlab;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private TextView tvWelcomeUser, tvRoleBadge;
    private ImageButton btnLogout;
    private EditText etSearchHome;
    private RecyclerView rvCategories, rvRecentNotes, rvPopularNotes;
    private BottomNavigationView bottomNavigation;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private CategoryAdapter categoryAdapter;
    private NoteAdapter recentNoteAdapter, popularNoteAdapter;
    private List<Category> categoryList;
    private List<Note> recentNotes, popularNotes;
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupUserInfo();
        setupCategories();
        setupNotesLists();
        setupSearch();
        setupBottomNavigation();
    }

    private void initViews() {
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvRoleBadge = findViewById(R.id.tvRoleBadge);
        btnLogout = findViewById(R.id.btnLogout);
        etSearchHome = findViewById(R.id.etSearchHome);
        rvCategories = findViewById(R.id.rvCategories);
        rvRecentNotes = findViewById(R.id.rvRecentNotes);
        rvPopularNotes = findViewById(R.id.rvPopularNotes);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        btnLogout.setOnClickListener(v -> {
            sessionManager.logoutUser();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void setupUserInfo() {
        tvWelcomeUser.setText("Welcome, " + sessionManager.getUserName() + "!");
        tvRoleBadge.setText(sessionManager.getUserRole());
    }

    private void setupCategories() {
        categoryList = new ArrayList<>();
        categoryList.add(new Category("All", true));
        categoryList.add(new Category("Programming", false));
        categoryList.add(new Category("Database", false));
        categoryList.add(new Category("Networks", false));
        categoryList.add(new Category("Operating Systems", false));

        categoryAdapter = new CategoryAdapter(categoryList, category -> {
            selectedCategory = category.getName();
            filterNotes(etSearchHome.getText().toString());
        });

        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);
    }

    private void setupNotesLists() {
        int currentUserId = sessionManager.getUserId();
        recentNotes = databaseHelper.getRecentNotes(10, currentUserId);
        popularNotes = databaseHelper.getPopularNotes(10, currentUserId);

        recentNoteAdapter = new NoteAdapter(new ArrayList<>(recentNotes), this);
        rvRecentNotes.setLayoutManager(new LinearLayoutManager(this));
        rvRecentNotes.setAdapter(recentNoteAdapter);

        popularNoteAdapter = new NoteAdapter(new ArrayList<>(popularNotes), this);
        rvPopularNotes.setLayoutManager(new LinearLayoutManager(this));
        rvPopularNotes.setAdapter(popularNoteAdapter);
    }

    private void setupSearch() {
        etSearchHome.setOnEditorActionListener((v, actionId, event) -> {
            String query = etSearchHome.getText().toString();
            Intent intent = new Intent(MainActivity.this, BrowseNotesActivity.class);
            intent.putExtra("search_query", query);
            startActivity(intent);
            return true;
        });

        etSearchHome.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterNotes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterNotes(String query) {
        int currentUserId = sessionManager.getUserId();
        List<Note> filtered = databaseHelper.searchNotes(query, selectedCategory, null, currentUserId);
        recentNoteAdapter.updateList(filtered);
        popularNoteAdapter.updateList(filtered);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_browse) {
                startActivity(new Intent(MainActivity.this, BrowseNotesActivity.class));
                return true;
            } else if (itemId == R.id.nav_upload) {
                startActivity(new Intent(MainActivity.this, UploadNoteActivity.class));
                return true;
            } else if (itemId == R.id.nav_bookmarks) {
                startActivity(new Intent(MainActivity.this, BookmarksActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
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
        int userId = sessionManager.getUserId();
        boolean isBookmarked = databaseHelper.toggleBookmark(userId, note.getId());
        note.setBookmarked(isBookmarked);
        
        String msg = isBookmarked ? "Added to bookmarks" : "Removed from bookmarks";
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        
        refreshNotes();
    }

    private void refreshNotes() {
        int currentUserId = sessionManager.getUserId();
        recentNotes = databaseHelper.getRecentNotes(10, currentUserId);
        popularNotes = databaseHelper.getPopularNotes(10, currentUserId);
        recentNoteAdapter.updateList(recentNotes);
        popularNoteAdapter.updateList(popularNotes);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isLoggedIn()) {
            refreshNotes();
        }
    }
}