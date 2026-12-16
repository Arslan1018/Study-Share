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

    private TextView tvWelcomeUser, tvRoleBadge, tvApiQuote;
    private ImageButton btnLogout;
    private EditText etSearchHome;
    private RecyclerView rvCategories, rvRecentNotes, rvPopularNotes;
    private BottomNavigationView bottomNavigation;

    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;
    private ApiService apiService;

    private CategoryAdapter categoryAdapter;
    private NoteAdapter recentNoteAdapter, popularNoteAdapter;
    private List<Category> categoryList;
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
        firebaseHelper = new FirebaseHelper();
        apiService = new ApiService();

        initViews();
        setupUserInfo();
        setupCategories();
        setupNotesLists();
        setupSearch();
        setupBottomNavigation();
        fetchRestApiQuote();
    }

    private void initViews() {
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvRoleBadge = findViewById(R.id.tvRoleBadge);
        tvApiQuote = findViewById(R.id.tvApiQuote);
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

    private void fetchRestApiQuote() {
        apiService.fetchEducationalQuote(new ApiService.ApiCallback<String>() {
            @Override
            public void onSuccess(String result) {
                if (tvApiQuote != null) {
                    tvApiQuote.setText(result);
                }
            }

            @Override
            public void onError(String error) {}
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
        recentNoteAdapter = new NoteAdapter(new ArrayList<>(), this);
        rvRecentNotes.setLayoutManager(new LinearLayoutManager(this));
        rvRecentNotes.setAdapter(recentNoteAdapter);

        popularNoteAdapter = new NoteAdapter(new ArrayList<>(), this);
        rvPopularNotes.setLayoutManager(new LinearLayoutManager(this));
        rvPopularNotes.setAdapter(popularNoteAdapter);

        refreshNotes();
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
        String currentUserId = sessionManager.getUserId();
        firebaseHelper.searchNotes(query, selectedCategory, 0, currentUserId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> data) {
                recentNoteAdapter.updateList(data);
                popularNoteAdapter.updateList(data);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(MainActivity.this, "Filter error: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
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
        String userId = sessionManager.getUserId();
        firebaseHelper.toggleBookmark(userId, note.getId(), new FirebaseHelper.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isBookmarked) {
                note.setBookmarked(isBookmarked);
                String msg = isBookmarked ? "Added to bookmarks" : "Removed from bookmarks";
                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                refreshNotes();
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(MainActivity.this, "Bookmark failed: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void refreshNotes() {
        String currentUserId = sessionManager.getUserId();
        firebaseHelper.getRecentNotes(10, currentUserId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> data) {
                recentNoteAdapter.updateList(data);
            }

            @Override
            public void onError(String errorMessage) {}
        });

        firebaseHelper.getPopularNotes(10, currentUserId, new FirebaseHelper.DataCallback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> data) {
                popularNoteAdapter.updateList(data);
            }

            @Override
            public void onError(String errorMessage) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isLoggedIn()) {
            refreshNotes();
        }
    }
}
