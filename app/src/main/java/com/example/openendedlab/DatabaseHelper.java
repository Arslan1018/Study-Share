package com.example.openendedlab;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "studyshare.db";
    private static final int DATABASE_VERSION = 3; // Incremented for complete rich dataset & real PDFs

    private final Context context;

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_NAME = "name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password_hash";
    public static final String COLUMN_USER_ROLE = "role";
    public static final String COLUMN_USER_CREATED_AT = "created_at";

    // Notes Table
    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_NOTE_ID = "id";
    public static final String COLUMN_NOTE_TITLE = "title";
    public static final String COLUMN_NOTE_SUBJECT = "subject";
    public static final String COLUMN_NOTE_SEMESTER = "semester";
    public static final String COLUMN_NOTE_DESCRIPTION = "description";
    public static final String COLUMN_NOTE_FILE_URI = "file_uri";
    public static final String COLUMN_NOTE_FILE_NAME = "file_name";
    public static final String COLUMN_NOTE_FILE_SIZE = "file_size";
    public static final String COLUMN_NOTE_UPLOADED_BY_ID = "uploaded_by_id";
    public static final String COLUMN_NOTE_UPLOADER_NAME = "uploader_name";
    public static final String COLUMN_NOTE_RATING_SUM = "rating_sum";
    public static final String COLUMN_NOTE_RATING_COUNT = "rating_count";
    public static final String COLUMN_NOTE_CREATED_AT = "created_at";

    // Bookmarks Table
    public static final String TABLE_BOOKMARKS = "bookmarks";
    public static final String COLUMN_BM_ID = "id";
    public static final String COLUMN_BM_USER_ID = "user_id";
    public static final String COLUMN_BM_NOTE_ID = "note_id";
    public static final String COLUMN_BM_CREATED_AT = "created_at";

    // Ratings Table
    public static final String TABLE_RATINGS = "ratings";
    public static final String COLUMN_RATING_ID = "id";
    public static final String COLUMN_RATING_USER_ID = "user_id";
    public static final String COLUMN_RATING_NOTE_ID = "note_id";
    public static final String COLUMN_RATING_VAL = "rating";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT NOT NULL, " +
                COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COLUMN_USER_PASSWORD + " TEXT NOT NULL, " +
                COLUMN_USER_ROLE + " TEXT NOT NULL, " +
                COLUMN_USER_CREATED_AT + " TEXT" +
                ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_NOTES_TABLE = "CREATE TABLE " + TABLE_NOTES + " (" +
                COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOTE_TITLE + " TEXT NOT NULL, " +
                COLUMN_NOTE_SUBJECT + " TEXT NOT NULL, " +
                COLUMN_NOTE_SEMESTER + " INTEGER NOT NULL, " +
                COLUMN_NOTE_DESCRIPTION + " TEXT, " +
                COLUMN_NOTE_FILE_URI + " TEXT, " +
                COLUMN_NOTE_FILE_NAME + " TEXT, " +
                COLUMN_NOTE_FILE_SIZE + " TEXT, " +
                COLUMN_NOTE_UPLOADED_BY_ID + " INTEGER, " +
                COLUMN_NOTE_UPLOADER_NAME + " TEXT, " +
                COLUMN_NOTE_RATING_SUM + " REAL DEFAULT 0, " +
                COLUMN_NOTE_RATING_COUNT + " INTEGER DEFAULT 0, " +
                COLUMN_NOTE_CREATED_AT + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_NOTE_UPLOADED_BY_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ")";
        db.execSQL(CREATE_NOTES_TABLE);

        String CREATE_BOOKMARKS_TABLE = "CREATE TABLE " + TABLE_BOOKMARKS + " (" +
                COLUMN_BM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_BM_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_BM_NOTE_ID + " INTEGER NOT NULL, " +
                COLUMN_BM_CREATED_AT + " TEXT, " +
                "UNIQUE(" + COLUMN_BM_USER_ID + ", " + COLUMN_BM_NOTE_ID + "), " +
                "FOREIGN KEY(" + COLUMN_BM_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY(" + COLUMN_BM_NOTE_ID + ") REFERENCES " + TABLE_NOTES + "(" + COLUMN_NOTE_ID + ")" +
                ")";
        db.execSQL(CREATE_BOOKMARKS_TABLE);

        String CREATE_RATINGS_TABLE = "CREATE TABLE " + TABLE_RATINGS + " (" +
                COLUMN_RATING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_RATING_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_RATING_NOTE_ID + " INTEGER NOT NULL, " +
                COLUMN_RATING_VAL + " REAL NOT NULL, " +
                "UNIQUE(" + COLUMN_RATING_USER_ID + ", " + COLUMN_RATING_NOTE_ID + "), " +
                "FOREIGN KEY(" + COLUMN_RATING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "), " +
                "FOREIGN KEY(" + COLUMN_RATING_NOTE_ID + ") REFERENCES " + TABLE_NOTES + "(" + COLUMN_NOTE_ID + ")" +
                ")";
        db.execSQL(CREATE_RATINGS_TABLE);

        seedDefaultUsers(db);
        seedSampleNotes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RATINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKMARKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedDefaultUsers(SQLiteDatabase db) {
        String currentDate = getCurrentDateTime();

        ContentValues adminValues = new ContentValues();
        adminValues.put(COLUMN_USER_NAME, "System Administrator");
        adminValues.put(COLUMN_USER_EMAIL, "admin@studyshare.com");
        adminValues.put(COLUMN_USER_PASSWORD, PasswordUtils.hashPassword("admin123"));
        adminValues.put(COLUMN_USER_ROLE, User.ROLE_ADMIN);
        adminValues.put(COLUMN_USER_CREATED_AT, currentDate);
        db.insert(TABLE_USERS, null, adminValues);

        ContentValues studentValues = new ContentValues();
        studentValues.put(COLUMN_USER_NAME, "John Student");
        studentValues.put(COLUMN_USER_EMAIL, "student@studyshare.com");
        studentValues.put(COLUMN_USER_PASSWORD, PasswordUtils.hashPassword("student123"));
        studentValues.put(COLUMN_USER_ROLE, User.ROLE_STUDENT);
        studentValues.put(COLUMN_USER_CREATED_AT, currentDate);
        db.insert(TABLE_USERS, null, studentValues);
    }

    private void seedSampleNotes(SQLiteDatabase db) {
        String date = getCurrentDateTime();

        // Semester 1
        createAndSeedNote(db, "Java Programming Basics & OOP", "Programming", 1,
                "Comprehensive notes covering Java syntax, classes, inheritance, polymorphism, and interfaces.",
                "Java_OOP_Guide.pdf", "1.8 MB", 1, "System Administrator", 24.5f, 5, date,
                "SECTION 1: Java Basics\nJava is an object-oriented programming language...\nSECTION 2: OOP Principles\n1. Encapsulation\n2. Abstraction\n3. Inheritance\n4. Polymorphism\nSUMMARY: Essential foundation for computer science students.");

        createAndSeedNote(db, "Calculus & Differential Equations", "Mathematics", 1,
                "Lecture notes on Limits, Derivatives, Integration, and First-order Ordinary Differential Equations.",
                "Calculus_Notes.pdf", "2.1 MB", 2, "John Student", 18.0f, 4, date,
                "SECTION 1: Derivatives and Limits\nFundamental theorems of calculus...\nSECTION 2: Integration\nDefinite and indefinite integrals with substitution rules.\nSUMMARY: Core mathematical techniques for engineering.");

        // Semester 2
        createAndSeedNote(db, "Data Structures & Algorithms in C++", "Programming", 2,
                "Covers Stacks, Queues, Linked Lists, Binary Search Trees, Graphs, and Sorting Algorithms.",
                "DSA_Cpp_Complete.pdf", "3.2 MB", 2, "John Student", 25.0f, 5, date,
                "SECTION 1: Data Structures\nArrays, Stacks, Queues, Linked Lists, Trees...\nSECTION 2: Algorithms\nBubble sort, Quick sort, Merge sort, Dijkstra Algorithm.\nSUMMARY: High-performance algorithm design principles.");

        createAndSeedNote(db, "Database Systems & SQL Queries", "Database", 2,
                "Complete reference for Relational Databases, ER Diagrams, Normalization (1NF-3NF), and SQL queries.",
                "DBMS_SQL_Notes.pdf", "2.4 MB", 1, "System Administrator", 22.0f, 5, date,
                "SECTION 1: Relational Model\nTables, primary keys, foreign keys, constraints...\nSECTION 2: SQL Queries\nSELECT, JOIN, GROUP BY, HAVING, subqueries, indexing.\nSUMMARY: Database design and query execution.");

        // Semester 3
        createAndSeedNote(db, "Computer Networks & TCP/IP Protocol", "Networks", 3,
                "Detailed overview of OSI 7 layers, TCP/UDP protocols, IP addressing, subnetting, and routers.",
                "Networks_TCPIP.pdf", "3.1 MB", 2, "John Student", 19.0f, 4, date,
                "SECTION 1: OSI & TCP/IP Stack\nApplication, Transport, Network, Data Link, Physical layers...\nSECTION 2: Subnetting & Routing\nIPv4/IPv6 CIDR notation and routing algorithms.\nSUMMARY: Fundamentals of modern internet infrastructure.");

        createAndSeedNote(db, "Operating Systems Architecture & Processes", "Operating Systems", 3,
                "Study guide on Process Management, CPU Scheduling, Deadlocks, Memory Management, and Virtual Memory.",
                "OS_Architecture.pdf", "2.5 MB", 1, "System Administrator", 23.0f, 5, date,
                "SECTION 1: Process Management\nThreads, process states, context switching, CPU schedulers...\nSECTION 2: Memory & Storage\nPaging, segmentation, virtual memory, page replacement.\nSUMMARY: Internal mechanics of modern OS kernels.");

        // Semester 4
        createAndSeedNote(db, "Software Engineering & Agile Methodologies", "Software Engineering", 4,
                "Covers SDLC models, Requirements Engineering, UML Diagrams, Agile Scrum framework, and CI/CD.",
                "Software_Eng_Agile.pdf", "1.9 MB", 1, "System Administrator", 21.0f, 5, date,
                "SECTION 1: Software Lifecycle\nWaterfall vs Agile Scrum, user stories, sprint planning...\nSECTION 2: Architecture & Testing\nUML sequence/class diagrams, unit and integration testing.\nSUMMARY: Best practices for engineering quality software.");

        createAndSeedNote(db, "Linear Algebra & Discrete Mathematics", "Mathematics", 4,
                "Matrices, Determinants, Vector Spaces, Eigenvalues, Graph Theory, and Propositional Logic.",
                "Linear_Algebra_Notes.pdf", "2.8 MB", 2, "John Student", 17.5f, 4, date,
                "SECTION 1: Matrices & Vector Spaces\nGaussian elimination, rank, determinants, eigenvalues...\nSECTION 2: Discrete Structures\nSets, relations, functions, graph theory, mathematical induction.\nSUMMARY: Mathematical foundations for computer graphics and AI.");

        // Semester 5
        createAndSeedNote(db, "Web Application Development & REST APIs", "Programming", 5,
                "Modern full-stack web development, HTML5, CSS3, JavaScript ES6, Node.js, and RESTful API design.",
                "Web_Dev_REST_API.pdf", "3.5 MB", 2, "John Student", 24.0f, 5, date,
                "SECTION 1: Frontend Technologies\nDOM manipulation, responsive layouts, asynchronous JS...\nSECTION 2: Backend APIs\nExpress.js middleware, JSON payloads, JWT authentication.\nSUMMARY: Building scalable modern web applications.");

        createAndSeedNote(db, "Advanced Database Management & NoSQL", "Database", 5,
                "Explores Transaction Processing, ACID properties, Indexing, MongoDB, Redis, and Distributed DBs.",
                "Advanced_DBMS_NoSQL.pdf", "2.7 MB", 1, "System Administrator", 20.0f, 4, date,
                "SECTION 1: Transactions & Concurrency\nTwo-phase locking, serializability, WAL logs...\nSECTION 2: NoSQL Systems\nDocument stores, Key-value databases, CAP theorem.\nSUMMARY: Managing high-throughput database clusters.");

        // Semester 6
        createAndSeedNote(db, "Network Security & Cryptography", "Networks", 6,
                "Symmetric/Asymmetric Encryption (AES, RSA), Hashing, Digital Signatures, Firewalls, and TLS/SSL.",
                "Network_Security_Crypto.pdf", "3.0 MB", 1, "System Administrator", 22.5f, 5, date,
                "SECTION 1: Cryptographic Algorithms\nAES, RSA, Diffie-Hellman key exchange, SHA-256...\nSECTION 2: Network Defenses\nPKI infrastructure, firewalls, VPNs, penetration testing.\nSUMMARY: Securing digital assets against cyber threats.");

        createAndSeedNote(db, "System Analysis & Software Architecture", "Software Engineering", 6,
                "Microservices vs Monoliths, Design Patterns (Gang of Four), System Scalability, and Refactoring.",
                "System_Analysis_Arch.pdf", "2.3 MB", 2, "John Student", 19.5f, 4, date,
                "SECTION 1: Architecture Styles\nLayered, Event-Driven, Microservices architectures...\nSECTION 2: Design Patterns\nSingleton, Factory, Observer, Strategy patterns.\nSUMMARY: Designing resilient, enterprise software systems.");

        // Semester 7
        createAndSeedNote(db, "Distributed Systems & Cloud Computing", "Operating Systems", 7,
                "Consensus Protocols (Raft, Paxos), MapReduce, Docker Containers, Kubernetes, and AWS Architecture.",
                "Distributed_Cloud_Systems.pdf", "3.8 MB", 1, "System Administrator", 23.5f, 5, date,
                "SECTION 1: Distributed Computing\nClock synchronization, RPCs, fault tolerance...\nSECTION 2: Cloud Infrastructure\nVirtualization, Containers, Serverless computing.\nSUMMARY: Building cloud-native distributed applications.");

        createAndSeedNote(db, "Probability & Numerical Methods", "Mathematics", 7,
                "Probability Distributions, Random Variables, Markov Chains, Numerical Interpolation, and Root Finding.",
                "Probability_Numerical_Methods.pdf", "2.2 MB", 2, "John Student", 18.5f, 4, date,
                "SECTION 1: Probability Distributions\nBinomial, Poisson, Gaussian distributions...\nSECTION 2: Numerical Algorithms\nNewton-Raphson, Simpson rule, Monte Carlo simulations.\nSUMMARY: Computational mathematics for engineering analyses.");

        // Semester 8
        createAndSeedNote(db, "Artificial Intelligence & Machine Learning", "Programming", 8,
                "Supervised & Unsupervised Learning, Linear Regression, Decision Trees, Neural Networks, and PyTorch.",
                "AI_Machine_Learning_Guide.pdf", "4.2 MB", 1, "System Administrator", 25.0f, 5, date,
                "SECTION 1: Machine Learning Foundations\nFeature engineering, gradient descent, overfitting...\nSECTION 2: Deep Learning\nPerceptrons, CNNs, Transformers, Model evaluation.\nSUMMARY: Applied AI and predictive modeling techniques.");

        createAndSeedNote(db, "DevOps, CI/CD & Software Quality Assurance", "Software Engineering", 8,
                "Automated Testing Pipelines, GitHub Actions, Infrastructure as Code, Monitoring, and SRE Principles.",
                "DevOps_QA_Handbook.pdf", "2.9 MB", 2, "John Student", 21.5f, 5, date,
                "SECTION 1: DevOps Culture\nContinuous Integration, Continuous Deployment, GitOps...\nSECTION 2: Quality Assurance\nTest-Driven Development (TDD), performance testing.\nSUMMARY: Automating software delivery pipelines.");
    }

    private void createAndSeedNote(SQLiteDatabase db, String title, String subject, int semester,
                                   String description, String fileName, String fileSize,
                                   int uploaderId, String uploaderName, float ratingSum, int ratingCount,
                                   String createdAt, String pdfBodyText) {

        String fileUri = SamplePdfGenerator.generateSamplePdf(context, fileName, title, subject, semester, pdfBodyText);

        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NOTE_TITLE, title);
        cv.put(COLUMN_NOTE_SUBJECT, subject);
        cv.put(COLUMN_NOTE_SEMESTER, semester);
        cv.put(COLUMN_NOTE_DESCRIPTION, description);
        cv.put(COLUMN_NOTE_FILE_URI, fileUri);
        cv.put(COLUMN_NOTE_FILE_NAME, fileName);
        cv.put(COLUMN_NOTE_FILE_SIZE, fileSize);
        cv.put(COLUMN_NOTE_UPLOADED_BY_ID, uploaderId);
        cv.put(COLUMN_NOTE_UPLOADER_NAME, uploaderName);
        cv.put(COLUMN_NOTE_RATING_SUM, ratingSum);
        cv.put(COLUMN_NOTE_RATING_COUNT, ratingCount);
        cv.put(COLUMN_NOTE_CREATED_AT, createdAt);
        db.insert(TABLE_NOTES, null, cv);
    }

    public boolean registerUser(String name, String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, name);
        values.put(COLUMN_USER_EMAIL, email.trim().toLowerCase());
        values.put(COLUMN_USER_PASSWORD, PasswordUtils.hashPassword(password));
        values.put(COLUMN_USER_ROLE, role);
        values.put(COLUMN_USER_CREATED_AT, getCurrentDateTime());

        long id = db.insert(TABLE_USERS, null, values);
        return id != -1;
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USER_EMAIL + "=?",
                new String[]{email.trim().toLowerCase()},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = PasswordUtils.hashPassword(password);

        Cursor cursor = db.query(TABLE_USERS,
                null,
                COLUMN_USER_EMAIL + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{email.trim().toLowerCase(), hashedPassword},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME));
            String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL));
            String passHash = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD));
            String role = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE));
            String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_CREATED_AT));

            user = new User(id, name, userEmail, passHash, role, createdAt);
            cursor.close();
        }
        return user;
    }

    public long insertNote(String title, String subject, int semester, String description,
                           String fileUri, String fileName, String fileSize, int uploaderId, String uploaderName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_NOTE_TITLE, title);
        cv.put(COLUMN_NOTE_SUBJECT, subject);
        cv.put(COLUMN_NOTE_SEMESTER, semester);
        cv.put(COLUMN_NOTE_DESCRIPTION, description);
        cv.put(COLUMN_NOTE_FILE_URI, fileUri);
        cv.put(COLUMN_NOTE_FILE_NAME, fileName);
        cv.put(COLUMN_NOTE_FILE_SIZE, fileSize);
        cv.put(COLUMN_NOTE_UPLOADED_BY_ID, uploaderId);
        cv.put(COLUMN_NOTE_UPLOADER_NAME, uploaderName);
        cv.put(COLUMN_NOTE_RATING_SUM, 0.0f);
        cv.put(COLUMN_NOTE_RATING_COUNT, 0);
        cv.put(COLUMN_NOTE_CREATED_AT, getCurrentDateTime());
        return db.insert(TABLE_NOTES, null, cv);
    }

    public List<Note> getAllNotes(int currentUserId) {
        return getNotesQuery(null, null, COLUMN_NOTE_CREATED_AT + " DESC", currentUserId);
    }

    public List<Note> getRecentNotes(int limit, int currentUserId) {
        return getNotesQuery(null, null, COLUMN_NOTE_CREATED_AT + " DESC LIMIT " + limit, currentUserId);
    }

    public List<Note> getPopularNotes(int limit, int currentUserId) {
        return getNotesQuery(null, null, "(" + COLUMN_NOTE_RATING_SUM + " / CASE WHEN " + COLUMN_NOTE_RATING_COUNT + "=0 THEN 1 ELSE " + COLUMN_NOTE_RATING_COUNT + " END) DESC LIMIT " + limit, currentUserId);
    }

    public List<Note> searchNotes(String query, String category, Integer semester, int currentUserId) {
        StringBuilder selection = new StringBuilder();
        List<String> argsList = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            selection.append("(").append(COLUMN_NOTE_TITLE).append(" LIKE ? OR ")
                    .append(COLUMN_NOTE_DESCRIPTION).append(" LIKE ? OR ")
                    .append(COLUMN_NOTE_SUBJECT).append(" LIKE ?)");
            String q = "%" + query.trim() + "%";
            argsList.add(q);
            argsList.add(q);
            argsList.add(q);
        }

        if (category != null && !category.trim().isEmpty() && !"All".equalsIgnoreCase(category) && !"All Subjects".equalsIgnoreCase(category)) {
            if (selection.length() > 0) selection.append(" AND ");
            selection.append(COLUMN_NOTE_SUBJECT).append(" = ?");
            argsList.add(category.trim());
        }

        if (semester != null && semester > 0) {
            if (selection.length() > 0) selection.append(" AND ");
            selection.append(COLUMN_NOTE_SEMESTER).append(" = ?");
            argsList.add(String.valueOf(semester));
        }

        String selectionStr = selection.length() > 0 ? selection.toString() : null;
        String[] selectionArgs = argsList.isEmpty() ? null : argsList.toArray(new String[0]);

        return getNotesQuery(selectionStr, selectionArgs, COLUMN_NOTE_CREATED_AT + " DESC", currentUserId);
    }

    private List<Note> getNotesQuery(String selection, String[] selectionArgs, String orderBy, int currentUserId) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, selection, selectionArgs, null, null, orderBy);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE));
                String subject = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_SUBJECT));
                int semester = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_SEMESTER));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_DESCRIPTION));
                String fileUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_FILE_URI));
                String fileName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_FILE_NAME));
                String fileSize = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_FILE_SIZE));
                int uploaderId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_UPLOADED_BY_ID));
                String uploaderName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_UPLOADER_NAME));
                float ratingSum = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_NOTE_RATING_SUM));
                int ratingCount = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_RATING_COUNT));
                String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CREATED_AT));

                Note note = new Note(id, title, subject, semester, description, fileUri, fileName, fileSize,
                        uploaderId, uploaderName, ratingSum, ratingCount, createdAt);

                if (currentUserId > 0) {
                    note.setBookmarked(isBookmarked(currentUserId, id));
                }

                notes.add(note);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return notes;
    }

    public boolean toggleBookmark(int userId, int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (isBookmarked(userId, noteId)) {
            db.delete(TABLE_BOOKMARKS,
                    COLUMN_BM_USER_ID + "=? AND " + COLUMN_BM_NOTE_ID + "=?",
                    new String[]{String.valueOf(userId), String.valueOf(noteId)});
            return false;
        } else {
            ContentValues cv = new ContentValues();
            cv.put(COLUMN_BM_USER_ID, userId);
            cv.put(COLUMN_BM_NOTE_ID, noteId);
            cv.put(COLUMN_BM_CREATED_AT, getCurrentDateTime());
            db.insert(TABLE_BOOKMARKS, null, cv);
            return true;
        }
    }

    public boolean isBookmarked(int userId, int noteId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BOOKMARKS,
                new String[]{COLUMN_BM_ID},
                COLUMN_BM_USER_ID + "=? AND " + COLUMN_BM_NOTE_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(noteId)},
                null, null, null);
        boolean bookmarked = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return bookmarked;
    }

    public List<Note> getBookmarkedNotes(int userId) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT n.* FROM " + TABLE_NOTES + " n INNER JOIN " + TABLE_BOOKMARKS + " b ON n." +
                COLUMN_NOTE_ID + " = b." + COLUMN_BM_NOTE_ID + " WHERE b." + COLUMN_BM_USER_ID + " = ? ORDER BY b." +
                COLUMN_BM_CREATED_AT + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE));
                String subject = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_SUBJECT));
                int semester = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_SEMESTER));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_DESCRIPTION));
                String fileUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_FILE_URI));
                String fileName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_FILE_NAME));
                String fileSize = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_FILE_SIZE));
                int uploaderId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_UPLOADED_BY_ID));
                String uploaderName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_UPLOADER_NAME));
                float ratingSum = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_NOTE_RATING_SUM));
                int ratingCount = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_RATING_COUNT));
                String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CREATED_AT));

                Note note = new Note(id, title, subject, semester, description, fileUri, fileName, fileSize,
                        uploaderId, uploaderName, ratingSum, ratingCount, createdAt);
                note.setBookmarked(true);
                notes.add(note);
            } while (cursor.moveToNext());
            cursor.close();
        }
        return notes;
    }

    public boolean addOrUpdateRating(int userId, int noteId, float rating) {
        SQLiteDatabase db = this.getWritableDatabase();
        float existingRating = getUserRating(userId, noteId);
        boolean isNewRating = (existingRating == 0.0f);

        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put(COLUMN_RATING_USER_ID, userId);
            cv.put(COLUMN_RATING_NOTE_ID, noteId);
            cv.put(COLUMN_RATING_VAL, rating);
            db.insertWithOnConflict(TABLE_RATINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);

            if (isNewRating) {
                db.execSQL("UPDATE " + TABLE_NOTES + " SET " +
                        COLUMN_NOTE_RATING_SUM + " = " + COLUMN_NOTE_RATING_SUM + " + " + rating + ", " +
                        COLUMN_NOTE_RATING_COUNT + " = " + COLUMN_NOTE_RATING_COUNT + " + 1 WHERE " +
                        COLUMN_NOTE_ID + " = " + noteId);
            } else {
                float diff = rating - existingRating;
                db.execSQL("UPDATE " + TABLE_NOTES + " SET " +
                        COLUMN_NOTE_RATING_SUM + " = " + COLUMN_NOTE_RATING_SUM + " + " + diff + " WHERE " +
                        COLUMN_NOTE_ID + " = " + noteId);
            }
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public float getUserRating(int userId, int noteId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_RATINGS,
                new String[]{COLUMN_RATING_VAL},
                COLUMN_RATING_USER_ID + "=? AND " + COLUMN_RATING_NOTE_ID + "=?",
                new String[]{String.valueOf(userId), String.valueOf(noteId)},
                null, null, null);
        float rating = 0.0f;
        if (cursor != null && cursor.moveToFirst()) {
            rating = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_RATING_VAL));
            cursor.close();
        }
        return rating;
    }

    public boolean deleteNote(int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BOOKMARKS, COLUMN_BM_NOTE_ID + "=?", new String[]{String.valueOf(noteId)});
        db.delete(TABLE_RATINGS, COLUMN_RATING_NOTE_ID + "=?", new String[]{String.valueOf(noteId)});
        int count = db.delete(TABLE_NOTES, COLUMN_NOTE_ID + "=?", new String[]{String.valueOf(noteId)});
        return count > 0;
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}