package com.example.myapplication.ui;

import android.graphics.Color;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Note;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface OnNoteInteractionListener {
        void onNoteClick(Note note);
        void onNoteDoubleClick(Note note);
        void onNoteLongClick(Note note);
        void onNoteShare(Note note);
    }

    private List<Note> notes = new ArrayList<>();
    private final OnNoteInteractionListener listener;

    public NoteAdapter(OnNoteInteractionListener listener) {
        this.listener = listener;
    }

    public void setNotes(List<Note> nouvellesNotes) {
        this.notes = nouvellesNotes;
        notifyDataSetChanged();
    }

    public Note getNoteAt(int position) {
        return notes.get(position);
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(notes.get(position));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    class NoteViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView carte;
        private final TextView titre;
        private final TextView date;
        private final ImageView iconeFavori;
        private final ImageView iconePartager;
        private Note noteCourante;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            carte = itemView.findViewById(R.id.carte_note);
            titre = itemView.findViewById(R.id.texte_titre);
            date = itemView.findViewById(R.id.texte_date);
            iconeFavori = itemView.findViewById(R.id.icone_favori);
            iconePartager = itemView.findViewById(R.id.icone_partager);

            GestureDetector gestureDetector = new GestureDetector(
                    itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {

                        @Override
                        public boolean onDown(MotionEvent e) {
                            return true;
                        }

                        @Override
                        public boolean onSingleTapConfirmed(MotionEvent e) {
                            if (noteCourante != null) listener.onNoteClick(noteCourante);
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(MotionEvent e) {
                            if (noteCourante != null) listener.onNoteDoubleClick(noteCourante);
                            return true;
                        }

                        @Override
                        public void onLongPress(MotionEvent e) {
                            if (noteCourante != null) listener.onNoteLongClick(noteCourante);
                        }
                    });

            itemView.setOnTouchListener((v, event) -> {
                gestureDetector.onTouchEvent(event);

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.setPressed(true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.setPressed(false);
                        break;
                }
                return true;
            });

            iconePartager.setOnClickListener(v -> {
                if (noteCourante != null) listener.onNoteShare(noteCourante);
            });
        }

        void bind(Note note) {
            this.noteCourante = note;
            titre.setText(note.getTitre());
            date.setText(formaterDate(note.getDateCreation()));
            carte.setCardBackgroundColor(Color.parseColor(note.getCouleurHex()));
            iconeFavori.setVisibility(note.isFavorite() ? View.VISIBLE : View.GONE);
        }

        private String formaterDate(long millisecondes) {
            SimpleDateFormat format = new SimpleDateFormat("dd MMM yyyy", Locale.FRENCH);
            return format.format(new Date(millisecondes));
        }
    }
}