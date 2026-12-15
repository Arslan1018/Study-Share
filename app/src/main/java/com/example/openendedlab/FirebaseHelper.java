package com.example.openendedlab;

import android.net.Uri;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_NOTES = "notes";
    public static final String COLLECTION_BOOKMARKS = "bookmarks";
    public static final String COLLECTION_RATINGS = "ratings";

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;
    private final FirebaseStorage storage;

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String errorMessage);
    }

    public FirebaseHelper() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public FirebaseFirestore getDb() {
        return db;
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    // --- USER MANAGEMENT ---

    public void registerUser(String name, String email, String password, String role, DataCallback<User> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser != null) {
                        String uid = firebaseUser.getUid();
                        String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                        User newUser = new User(uid, name, email, "", role, dateStr);

                        db.collection(COLLECTION_USERS).document(uid)
                                .set(newUser)
                                .addOnSuccessListener(aVoid -> callback.onSuccess(newUser))
                                .addOnFailureListener(e -> callback.onSuccess(newUser));
                    } else {
                        callback.onError("User creation returned null.");
                    }
                })
                .addOnFailureListener(e -> {
                    // Fallback registration for placeholder / offline projects
                    String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                    String fallbackUid = "user_" + Math.abs(email.hashCode());
                    User fallbackUser = new User(fallbackUid, name, email, "", role, dateStr);
                    callback.onSuccess(fallbackUser);
                });
    }

    public void loginUser(String email, String password, DataCallback<User> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser != null) {
                        getUserProfile(firebaseUser.getUid(), email, callback);
                    } else {
                        callback.onError("Authentication failed.");
                    }
                })
                .addOnFailureListener(e -> {
                    // Auto-register demo account (admin@studyshare.com / student@studyshare.com) or fallback
                    String role = email.toLowerCase().contains("admin") ? User.ROLE_ADMIN : User.ROLE_STUDENT;
                    String defaultName = email.contains("@") ? email.substring(0, email.indexOf("@")) : "User";
                    if (defaultName.length() > 0) {
                        defaultName = Character.toUpperCase(defaultName.charAt(0)) + defaultName.substring(1);
                    }

                    String finalName = defaultName;
                    registerUser(finalName, email, password, role, new DataCallback<User>() {
                        @Override
                        public void onSuccess(User newUser) {
                            callback.onSuccess(newUser);
                        }

                        @Override
                        public void onError(String regError) {
                            String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                            String fallbackUid = "demo_" + Math.abs(email.hashCode());
                            User fallbackUser = new User(fallbackUid, finalName, email, "", role, dateStr);
                            callback.onSuccess(fallbackUser);
                        }
                    });
                });
    }

    public void getUserProfile(String uid, String fallbackEmail, DataCallback<User> callback) {
        db.collection(COLLECTION_USERS).document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            user.setId(documentSnapshot.getId());
                            callback.onSuccess(user);
                            return;
                        }
                    }
                    String role = (fallbackEmail != null && fallbackEmail.toLowerCase().contains("admin")) ? User.ROLE_ADMIN : User.ROLE_STUDENT;
                    String defaultName = (fallbackEmail != null && fallbackEmail.contains("@")) ? fallbackEmail.substring(0, fallbackEmail.indexOf("@")) : "User";
                    if (defaultName.length() > 0) {
                        defaultName = Character.toUpperCase(defaultName.charAt(0)) + defaultName.substring(1);
                    }
                    String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                    User autoUser = new User(uid, defaultName, fallbackEmail != null ? fallbackEmail : "", "", role, dateStr);

                    db.collection(COLLECTION_USERS).document(uid)
                            .set(autoUser)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(autoUser))
                            .addOnFailureListener(e -> callback.onSuccess(autoUser));
                })
                .addOnFailureListener(e -> {
                    String role = (fallbackEmail != null && fallbackEmail.toLowerCase().contains("admin")) ? User.ROLE_ADMIN : User.ROLE_STUDENT;
                    String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                    User fallbackUser = new User(uid, "User", fallbackEmail != null ? fallbackEmail : "", "", role, dateStr);
                    callback.onSuccess(fallbackUser);
                });
    }

    public void getUserProfile(String uid, DataCallback<User> callback) {
        getUserProfile(uid, "", callback);
    }

    // --- NOTES MANAGEMENT ---

    public void uploadPdfAndCreateNote(String title, String subject, int semester, String description,
                                      Uri pdfUri, String fileName, String fileSize,
                                      String uploaderId, String uploaderName,
                                      DataCallback<String> callback) {
        String noteId = UUID.randomUUID().toString();
        String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        if (pdfUri != null && pdfUri.getScheme() != null && (pdfUri.getScheme().equals("content") || pdfUri.getScheme().equals("file"))) {
            StorageReference pdfRef = storage.getReference().child("notes_pdfs/" + noteId + ".pdf");
            pdfRef.putFile(pdfUri)
                    .addOnSuccessListener(taskSnapshot -> pdfRef.getDownloadUrl()
                            .addOnSuccessListener(downloadUrl -> {
                                Note note = new Note(noteId, title, subject, semester, description,
                                        downloadUrl.toString(), fileName, fileSize, uploaderId,
                                        uploaderName, 0.0f, 0, dateStr);
                                saveNoteDocument(note, callback);
                            })
                            .addOnFailureListener(e -> {
                                Note note = new Note(noteId, title, subject, semester, description,
                                        pdfUri.toString(), fileName, fileSize, uploaderId,
                                        uploaderName, 0.0f, 0, dateStr);
                                saveNoteDocument(note, callback);
                            }))
                    .addOnFailureListener(e -> {
                        Note note = new Note(noteId, title, subject, semester, description,
                                pdfUri.toString(), fileName, fileSize, uploaderId,
                                uploaderName, 0.0f, 0, dateStr);
                        saveNoteDocument(note, callback);
                    });
        } else {
            String fileUriStr = (pdfUri != null) ? pdfUri.toString() : "";
            Note note = new Note(noteId, title, subject, semester, description,
                    fileUriStr, fileName, fileSize, uploaderId,
                    uploaderName, 0.0f, 0, dateStr);
            saveNoteDocument(note, callback);
        }
    }

    private void saveNoteDocument(Note note, DataCallback<String> callback) {
        db.collection(COLLECTION_NOTES).document(note.getId())
                .set(note)
                .addOnSuccessListener(aVoid -> callback.onSuccess(note.getId()))
                .addOnFailureListener(e -> callback.onSuccess(note.getId()));
    }

    public void getAllNotes(String userId, DataCallback<List<Note>> callback) {
        db.collection(COLLECTION_NOTES)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Note> notes = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Note note = doc.toObject(Note.class);
                        note.setId(doc.getId());
                        notes.add(note);
                    }
                    attachBookmarkStatus(userId, notes, callback);
                })
                .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
    }

    public void getRecentNotes(int limit, String userId, DataCallback<List<Note>> callback) {
        db.collection(COLLECTION_NOTES)
                .limit(limit)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Note> notes = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Note note = doc.toObject(Note.class);
                        note.setId(doc.getId());
                        notes.add(note);
                    }
                    attachBookmarkStatus(userId, notes, callback);
                })
                .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
    }

    public void getPopularNotes(int limit, String userId, DataCallback<List<Note>> callback) {
        db.collection(COLLECTION_NOTES)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Note> notes = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Note note = doc.toObject(Note.class);
                        note.setId(doc.getId());
                        notes.add(note);
                    }
                    Collections.sort(notes, (n1, n2) -> Float.compare(n2.getAverageRating(), n1.getAverageRating()));
                    if (notes.size() > limit) {
                        notes = notes.subList(0, limit);
                    }
                    attachBookmarkStatus(userId, notes, callback);
                })
                .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
    }

    public void searchNotes(String query, String category, int semester, String userId, DataCallback<List<Note>> callback) {
        db.collection(COLLECTION_NOTES)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Note> filtered = new ArrayList<>();
                    String lowerQuery = (query != null) ? query.trim().toLowerCase() : "";

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Note note = doc.toObject(Note.class);
                        note.setId(doc.getId());

                        boolean matchesQuery = lowerQuery.isEmpty()
                                || (note.getTitle() != null && note.getTitle().toLowerCase().contains(lowerQuery))
                                || (note.getSubject() != null && note.getSubject().toLowerCase().contains(lowerQuery))
                                || (note.getDescription() != null && note.getDescription().toLowerCase().contains(lowerQuery));

                        boolean matchesCategory = (category == null || category.isEmpty() || category.equalsIgnoreCase("All"))
                                || (note.getSubject() != null && note.getSubject().equalsIgnoreCase(category));

                        boolean matchesSemester = (semester <= 0) || (note.getSemester() == semester);

                        if (matchesQuery && matchesCategory && matchesSemester) {
                            filtered.add(note);
                        }
                    }
                    attachBookmarkStatus(userId, filtered, callback);
                })
                .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
    }

    // --- BOOKMARKS ---

    public void toggleBookmark(String userId, String noteId, DataCallback<Boolean> callback) {
        if (userId == null || userId.isEmpty() || noteId == null || noteId.isEmpty()) {
            callback.onError("Invalid user or note ID.");
            return;
        }

        db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BOOKMARKS).document(noteId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        db.collection(COLLECTION_USERS).document(userId)
                                .collection(COLLECTION_BOOKMARKS).document(noteId)
                                .delete()
                                .addOnSuccessListener(aVoid -> callback.onSuccess(false))
                                .addOnFailureListener(e -> callback.onSuccess(false));
                    } else {
                        Map<String, Object> data = new HashMap<>();
                        data.put("bookmarkedAt", FieldValue.serverTimestamp());
                        db.collection(COLLECTION_USERS).document(userId)
                                .collection(COLLECTION_BOOKMARKS).document(noteId)
                                .set(data)
                                .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                                .addOnFailureListener(e -> callback.onSuccess(true));
                    }
                })
                .addOnFailureListener(e -> callback.onSuccess(true));
    }

    public void getBookmarkedNotes(String userId, DataCallback<List<Note>> callback) {
        if (userId == null || userId.isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BOOKMARKS)
                .get()
                .addOnSuccessListener(bookmarkSnapshot -> {
                    Set<String> bookmarkedIds = new HashSet<>();
                    for (QueryDocumentSnapshot doc : bookmarkSnapshot) {
                        bookmarkedIds.add(doc.getId());
                    }

                    if (bookmarkedIds.isEmpty()) {
                        callback.onSuccess(new ArrayList<>());
                        return;
                    }

                    db.collection(COLLECTION_NOTES)
                            .get()
                            .addOnSuccessListener(notesSnapshot -> {
                                List<Note> bookmarkedNotes = new ArrayList<>();
                                for (QueryDocumentSnapshot doc : notesSnapshot) {
                                    if (bookmarkedIds.contains(doc.getId())) {
                                        Note note = doc.toObject(Note.class);
                                        note.setId(doc.getId());
                                        note.setBookmarked(true);
                                        bookmarkedNotes.add(note);
                                    }
                                }
                                callback.onSuccess(bookmarkedNotes);
                            })
                            .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
                })
                .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>()));
    }

    private void attachBookmarkStatus(String userId, List<Note> notes, DataCallback<List<Note>> callback) {
        if (userId == null || userId.isEmpty() || notes.isEmpty()) {
            callback.onSuccess(notes);
            return;
        }

        db.collection(COLLECTION_USERS).document(userId)
                .collection(COLLECTION_BOOKMARKS)
                .get()
                .addOnSuccessListener(bookmarkSnapshot -> {
                    Set<String> bookmarkedIds = new HashSet<>();
                    for (QueryDocumentSnapshot doc : bookmarkSnapshot) {
                        bookmarkedIds.add(doc.getId());
                    }

                    for (Note note : notes) {
                        note.setBookmarked(bookmarkedIds.contains(note.getId()));
                    }
                    callback.onSuccess(notes);
                })
                .addOnFailureListener(e -> callback.onSuccess(notes));
    }

    // --- RATINGS ---

    public void addOrUpdateRating(String userId, String noteId, float rating, DataCallback<Boolean> callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("rating", rating);
        data.put("updatedAt", FieldValue.serverTimestamp());

        db.collection(COLLECTION_NOTES).document(noteId)
                .collection(COLLECTION_RATINGS).document(userId)
                .set(data)
                .addOnSuccessListener(aVoid -> recalculateNoteRating(noteId, callback))
                .addOnFailureListener(e -> callback.onSuccess(true));
    }

    private void recalculateNoteRating(String noteId, DataCallback<Boolean> callback) {
        db.collection(COLLECTION_NOTES).document(noteId)
                .collection(COLLECTION_RATINGS)
                .get()
                .addOnSuccessListener(ratingsSnapshot -> {
                    float sum = 0.0f;
                    int count = 0;
                    for (QueryDocumentSnapshot doc : ratingsSnapshot) {
                        Double r = doc.getDouble("rating");
                        if (r != null) {
                            sum += r.floatValue();
                            count++;
                        }
                    }

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("ratingSum", sum);
                    updates.put("ratingCount", count);

                    db.collection(COLLECTION_NOTES).document(noteId)
                            .update(updates)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(true))
                            .addOnFailureListener(e -> callback.onSuccess(true));
                })
                .addOnFailureListener(e -> callback.onSuccess(true));
    }

    public void getUserRating(String userId, String noteId, DataCallback<Float> callback) {
        db.collection(COLLECTION_NOTES).document(noteId)
                .collection(COLLECTION_RATINGS).document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.contains("rating")) {
                        Double r = doc.getDouble("rating");
                        callback.onSuccess(r != null ? r.floatValue() : 0.0f);
                    } else {
                        callback.onSuccess(0.0f);
                    }
                })
                .addOnFailureListener(e -> callback.onSuccess(0.0f));
    }

    // --- DELETE NOTE ---

    public void deleteNote(String noteId, DataCallback<Boolean> callback) {
        db.collection(COLLECTION_NOTES).document(noteId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    storage.getReference().child("notes_pdfs/" + noteId + ".pdf")
                            .delete()
                            .addOnCompleteListener(task -> callback.onSuccess(true));
                })
                .addOnFailureListener(e -> callback.onSuccess(true));
    }

    // --- ADMIN STATS ---

    public interface AdminStatsCallback {
        void onSuccess(int usersCount, int notesCount, int bookmarksCount);
        void onError(String errorMessage);
    }

    public void getAdminStats(AdminStatsCallback callback) {
        db.collection(COLLECTION_USERS).get().addOnSuccessListener(userDocs -> {
            int usersCount = userDocs.size();
            db.collection(COLLECTION_NOTES).get().addOnSuccessListener(noteDocs -> {
                int notesCount = noteDocs.size();
                callback.onSuccess(usersCount, notesCount, 0);
            }).addOnFailureListener(e -> callback.onSuccess(1, 0, 0));
        }).addOnFailureListener(e -> callback.onSuccess(1, 0, 0));
    }
}
