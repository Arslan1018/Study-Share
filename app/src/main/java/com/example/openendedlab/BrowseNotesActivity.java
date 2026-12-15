package com.example.openendedlab;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BrowseNotesActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private ImageButton btnBack;
    private EditText etSearchBrowse;
    private Spinner spinnerFilterCategory, spinnerFilterSemester, spinnerSortBy;
    private RecyclerView rvBrowseNotes;
    private TextView tvEmptyBrowse;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private NoteAdapter noteAdapter;
    private List<Note> noteList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_notes);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupFilters();
        loadNotes();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etSearchBrowse = findViewById(R.id.etSearchBrowse);
        spinnerFilterCategory = findViewById(R.id.spinnerFilterCategory);
        spinnerFilterSemester = findViewById(R.id.spinnerFilterSemester);
        spinnerSortBy = findViewById(R.id.spinnerSortBy);
        rvBrowseNotes = findViewById(R.id.rvBrowseNotes);
        tvEmptyBrowse = findViewById(R.id.tvEmptyBrowse);

        btnBack.setOnClickListener(v -> finish());

        noteList = new ArrayList<>();
        noteAdapter = new NoteAdapter(noteList, this);
        rvBrowseNotes.setLayoutManager(new LinearLayoutManager(this));
        rvBrowseNotes.setAdapter(noteAdapter);

        etSearchBrowse.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadNotes();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilters() {
        String[] categories = {"All Subjects", "Programming", "Database", "Networks", "Operating Systems", "Mathematics", "Software Engineering"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerFilterCategory.setAdapter(catAdapter);

        String[] semesters = {"All Semesters", "Sem 1", "Sem 2", "Sem 3", "Sem 4", "Sem 5", "Sem 6", "Sem 7", "Sem 8"};
        ArrayAdapter<String> semAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, semesters);
        spinnerFilterSemester.setAdapter(semAdapter);

        String[] sortOptions = {"Newest First", "Highest Rated"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sortOptions);
        spinnerSortBy.setAdapter(sortAdapter);

        AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadNotes();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerFilterCategory.setOnItemSelectedListener(spinnerListener);
        spinnerFilterSemester.setOnItemSelectedListener(spinnerListener);
        spinnerSortBy.setOnItemSelectedListener(spinnerListener);
    }

    private void loadNotes() {
        int currentUserId = sessionManager.getUserId();
        String query = etSearchBrowse.getText().toString();
        
        String category = spinnerFilterCategory.getSelectedItem() != null ? spinnerFilterCategory.getSelectedItem().toString() : "All Subjects";
        if ("All Subjects".equalsIgnoreCase(category)) category = "All";

        int semPos = spinnerFilterSemester.getSelectedItemPosition();
        Integer semester = semPos > 0 ? semPos : null;

        List<Note> results = databaseHelper.searchNotes(query, category, semester, currentUserId);

        int sortPos = spinnerSortBy.getSelectedItemPosition();
        if (sortPos == 1) { // Highest Rated
            Collections.sort(results, (n1, n2) -> Float.compare(n2.getAverageRating(), n1.getAverageRating()));
        }

        noteList = results;
        noteAdapter.updateList(noteList);

        if (noteList.isEmpty()) {
            tvEmptyBrowse.setVisibility(View.VISIBLE);
        } else {
            tvEmptyBrowse.setVisibility(View.GONE);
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
        boolean isBookmarked = databaseHelper.toggleBookmark(userId, note.getId());
        note.setBookmarked(isBookmarked);
        noteAdapter.notifyItemChanged(position);

        String msg = isBookmarked ? "Added to bookmarks" : "Removed from bookmarks";
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }
}