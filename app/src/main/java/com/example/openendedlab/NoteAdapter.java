package com.example.openendedlab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface OnNoteClickListener {
        void onNoteClick(Note note);
        void onBookmarkClick(Note note, int position);
    }

    private final List<Note> noteList;
    private final OnNoteClickListener listener;

    public NoteAdapter(List<Note> noteList, OnNoteClickListener listener) {
        this.noteList = noteList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);

        holder.tvNoteTitle.setText(note.getTitle());
        holder.tvUploader.setText("By " + note.getUploaderName());
        holder.tvSubjectTag.setText(note.getSubject());
        holder.tvSemesterTag.setText("Sem " + note.getSemester());

        float avgRating = note.getAverageRating();
        holder.tvRating.setText(String.format(Locale.getDefault(), "%.1f (%d)", avgRating, note.getRatingCount()));

        if (note.isBookmarked()) {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
        } else {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onNoteClick(note);
        });

        holder.btnBookmark.setOnClickListener(v -> {
            if (listener != null) listener.onBookmarkClick(note, holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return noteList != null ? noteList.size() : 0;
    }

    public void updateList(List<Note> newNotes) {
        noteList.clear();
        if (newNotes != null) {
            noteList.addAll(newNotes);
        }
        notifyDataSetChanged();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoteTitle, tvUploader, tvSubjectTag, tvSemesterTag, tvRating;
        ImageButton btnBookmark;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoteTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvUploader = itemView.findViewById(R.id.tvUploader);
            tvSubjectTag = itemView.findViewById(R.id.tvSubjectTag);
            tvSemesterTag = itemView.findViewById(R.id.tvSemesterTag);
            tvRating = itemView.findViewById(R.id.tvRating);
            btnBookmark = itemView.findViewById(R.id.btnBookmark);
        }
    }
}