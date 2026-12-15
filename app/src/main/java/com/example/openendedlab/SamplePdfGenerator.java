package com.example.openendedlab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;

public class SamplePdfGenerator {

    public static Uri getOrGeneratePdfUri(Context context, Note note) {
        if (note == null) return null;
        String fileName = note.getFileName() != null ? note.getFileName() : "study_note.pdf";
        if (!fileName.endsWith(".pdf")) {
            fileName = fileName + ".pdf";
        }
        String content = getContentForNote(note);
        String pdfFilePath = generateSamplePdf(context, fileName, note.getTitle(), note.getSubject(), note.getSemester(), content);

        if (pdfFilePath != null && !pdfFilePath.isEmpty()) {
            try {
                Uri rawUri = Uri.parse(pdfFilePath);
                if ("file".equalsIgnoreCase(rawUri.getScheme())) {
                    File file = new File(rawUri.getPath());
                    return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
                }
                return rawUri;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static String getContentForNote(Note note) {
        if (note == null) return "Sample Educational Note Content";

        String subject = note.getSubject() != null ? note.getSubject().toLowerCase() : "";
        String title = note.getTitle() != null ? note.getTitle() : "Study Note";

        StringBuilder sb = new StringBuilder();
        sb.append("SECTION 1: OVERVIEW & KEY CONCEPTS\n");
        sb.append(title).append(" provides core foundation concepts for ").append(note.getSubject()).append(" (Semester ").append(note.getSemester()).append(").\n");
        sb.append("Key objectives include understanding theoretical principles, practical applications, problem-solving techniques, and exam preparation strategies.\n\n");

        if (subject.contains("program") || subject.contains("java") || subject.contains("python")) {
            sb.append("SECTION 2: CORE CONCEPTS & CODE STRUCTURES\n");
            sb.append("- Object-Oriented Principles: Encapsulation, Inheritance, Polymorphism, Abstraction.\n");
            sb.append("- Data Structures: Arrays, ArrayList, LinkedList, HashMap, Trees, and Graphs.\n");
            sb.append("- Control Flow: Conditional branching (if-else, switch) and Loops (for, while, do-while).\n");
            sb.append("- Exception Handling: try-catch-finally blocks, custom exceptions, and memory safety.\n\n");
            sb.append("SECTION 3: PRACTICAL EXAMPLE & BEST PRACTICES\n");
            sb.append("1. Always follow standard naming conventions (CamelCase for classes, camelCase for methods).\n");
            sb.append("2. Ensure modular design using Single Responsibility Principle (SRP).\n");
            sb.append("3. Optimize algorithm complexity: Aim for O(N log N) or lower runtime efficiency.\n\n");
        } else if (subject.contains("database") || subject.contains("sql") || subject.contains("dbms")) {
            sb.append("SECTION 2: DATABASE DESIGN & SQL QUERYING\n");
            sb.append("- Entity-Relationship (ER) Modeling: Entities, Attributes, Keys (Primary, Foreign, Composite).\n");
            sb.append("- Relational Algebra: Selection, Projection, Cartesian Product, Joins (Inner, Left, Right).\n");
            sb.append("- SQL DDL & DML Commands: CREATE, ALTER, DROP, SELECT, INSERT, UPDATE, DELETE.\n");
            sb.append("- Normalization: 1NF (atomic values), 2NF (remove partial dep), 3NF (remove transitive dep), BCNF.\n\n");
            sb.append("SECTION 3: TRANSACTIONS & PERFORMANCE TUNING\n");
            sb.append("1. ACID Properties: Atomicity, Consistency, Isolation, Durability.\n");
            sb.append("2. Database Indexing: Use B-Tree / B+ Tree indexes on frequently queried columns.\n");
            sb.append("3. NoSQL Alternatives: Key-Value, Document (MongoDB), Columnar (Cassandra), Graph (Neo4j).\n\n");
        } else if (subject.contains("network") || subject.contains("cyber") || subject.contains("security")) {
            sb.append("SECTION 2: NETWORKING PROTOCOLS & SECURITY\n");
            sb.append("- OSI 7-Layer Model: Physical, Data Link, Network, Transport, Session, Presentation, Application.\n");
            sb.append("- TCP vs UDP: Connection-oriented 3-way handshake vs Connectionless fast datagrams.\n");
            sb.append("- IP Addressing & Subnetting: IPv4 (32-bit), IPv6 (128-bit), CIDR notation, and Network Masks.\n");
            sb.append("- Cryptography: Symmetric (AES), Asymmetric (RSA), Hashing (SHA-256), PKI & SSL/TLS.\n\n");
            sb.append("SECTION 3: ROUTING ALGORITHMS & SECURITY BEST PRACTICES\n");
            sb.append("1. Distance Vector (RIP) vs Link State (OSPF, Dijkstra's algorithm).\n");
            sb.append("2. Implement Firewalls, IDS/IPS systems, and Network Address Translation (NAT).\n");
            sb.append("3. Secure socket communications using TLS 1.3 protocol encryption.\n\n");
        } else if (subject.contains("operat") || subject.contains("system") || subject.contains("cloud")) {
            sb.append("SECTION 2: OS ARCHITECTURE & KERNEL MANAGEMENT\n");
            sb.append("- Process Control Block (PCB): Process states (New, Ready, Running, Waiting, Terminated).\n");
            sb.append("- CPU Scheduling: FCFS, Shortest Job First (SJF), Round Robin (RR), Priority Scheduling.\n");
            sb.append("- Concurrency & Synchronization: Race Conditions, Mutex Locks, Semaphores, Deadlock prevention.\n");
            sb.append("- Virtual Memory: Paging, Segmentation, TLB caching, Page Faults, LRU replacement.\n\n");
            sb.append("SECTION 3: SYSTEM PERFORMANCES & CLOUD DEPLOYMENT\n");
            sb.append("1. I/O Management: Disk scheduling (SCAN, C-SCAN, LOOK).\n");
            sb.append("2. Containers & Virtualization: Hypervisors, Docker, Kubernetes container management.\n");
            sb.append("3. Distributed File Systems: HDFS, NFS, and Cloud Object Storage S3.\n\n");
        } else if (subject.contains("math") || subject.contains("calculus") || subject.contains("algebra")) {
            sb.append("SECTION 2: MATHEMATICAL FORMULAS & PROOFS\n");
            sb.append("- Propositional Logic: Truth tables, Tautologies, De Morgan's Laws, Logical Equivalences.\n");
            sb.append("- Graph Theory: Vertices V, Edges E, Eulerian & Hamiltonian circuits, Trees & Spanning Trees.\n");
            sb.append("- Linear Algebra: Matrices, Determinants, Matrix Inversion, Eigenvalues, Eigenvectors.\n");
            sb.append("- Calculus: Derivatives (rate of change), Integrals (area under curve), Series expansions.\n\n");
            sb.append("SECTION 3: ALGORITHMIC APPLICATIONS\n");
            sb.append("1. Combinatorics: Permutations P(n, r) and Combinations C(n, r).\n");
            sb.append("2. Probability & Statistics: Bayes' Theorem, Random Variables, Normal Distribution.\n");
            sb.append("3. Applications in Computer Graphics, Machine Learning, and Cryptographic Security.\n\n");
        } else {
            sb.append("SECTION 2: SYSTEM ARCHITECTURE & METHODOLOGY\n");
            sb.append("- Requirements Analysis: Functional & Non-Functional requirements specification.\n");
            sb.append("- Software Design Patterns: Creational (Singleton, Factory), Structural (Adapter), Behavioral (Observer).\n");
            sb.append("- Software Testing: Unit Testing, Integration Testing, System Testing, Acceptance Testing.\n");
            sb.append("- Maintenance & DevOps: CI/CD automation, Version Control (Git), Monitoring & Telemetry.\n\n");
            sb.append("SECTION 3: SUMMARY & EXAM PREPARATION TIPS\n");
            sb.append("1. Review all key definitions, diagrams, and formulas presented in this document.\n");
            sb.append("2. Practice past exam papers and end-of-chapter review problems.\n");
            sb.append("3. Collaborate with peers on StudyShare to discuss complex concepts.\n\n");
        }

        sb.append("SUMMARY & REFERENCE\n");
        sb.append("Document: ").append(note.getFileName()).append(" • Size: ").append(note.getFileSize()).append("\n");
        sb.append("Published on StudyShare Educational Platform.");

        return sb.toString();
    }

    public static String generateSamplePdf(Context context, String fileName, String title, String subject, int semester, String content) {
        try {
            File pdfDir = new File(context.getFilesDir(), "pdfs");
            if (!pdfDir.exists()) {
                pdfDir.mkdirs();
            }
            File pdfFile = new File(pdfDir, fileName);

            PdfDocument document = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            Paint paint = new Paint();

            // Header Bar
            paint.setColor(Color.parseColor("#1976D2"));
            canvas.drawRect(0, 0, 595, 90, paint);

            // Title in Header
            paint.setColor(Color.WHITE);
            paint.setTextSize(22);
            paint.setFakeBoldText(true);
            canvas.drawText("StudyShare Educational Note", 30, 45, paint);

            paint.setTextSize(14);
            paint.setFakeBoldText(false);
            canvas.drawText(subject + " • Semester " + semester, 30, 70, paint);

            // Document Title Body
            paint.setColor(Color.parseColor("#1C1B1F"));
            paint.setTextSize(18);
            paint.setFakeBoldText(true);
            canvas.drawText(title, 30, 130, paint);

            // Divider Line
            paint.setColor(Color.parseColor("#1976D2"));
            paint.setStrokeWidth(2);
            canvas.drawLine(30, 145, 565, 145, paint);

            // Content Body Text
            paint.setColor(Color.parseColor("#49454F"));
            paint.setTextSize(12);
            paint.setFakeBoldText(false);

            String[] lines = content.split("\n");
            int yPos = 175;
            for (String line : lines) {
                if (line.startsWith("SECTION") || line.startsWith("CHAPTER") || line.startsWith("MODULE") || line.startsWith("SUMMARY")) {
                    paint.setColor(Color.parseColor("#0D47A1"));
                    paint.setTextSize(14);
                    paint.setFakeBoldText(true);
                    yPos += 8;
                } else {
                    paint.setColor(Color.parseColor("#333333"));
                    paint.setTextSize(12);
                    paint.setFakeBoldText(false);
                }

                if (line.length() > 70) {
                    int mid = line.lastIndexOf(" ", 70);
                    if (mid == -1) mid = 70;
                    canvas.drawText(line.substring(0, mid), 30, yPos, paint);
                    yPos += 18;
                    canvas.drawText(line.substring(mid).trim(), 30, yPos, paint);
                } else {
                    canvas.drawText(line, 30, yPos, paint);
                }
                yPos += 20;

                if (yPos > 770) break;
            }

            // Footer
            paint.setColor(Color.parseColor("#1976D2"));
            canvas.drawRect(0, 800, 595, 842, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(10);
            canvas.drawText("Generated by StudyShare App • Share Knowledge. Learn Together.", 30, 822, paint);

            document.finishPage(page);

            FileOutputStream fos = new FileOutputStream(pdfFile);
            document.writeTo(fos);
            document.close();
            fos.close();

            return Uri.fromFile(pdfFile).toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
