package com.example.myapplication.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.myapplication.model.Note;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NoteRepository {

    private final NoteDao noteDao;
    private final ExecutorService executorService;

    public NoteRepository(Application application) {
        NoteDatabase database = NoteDatabase.getInstance(application);
        noteDao = database.noteDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Note>> getAllNotes() {
        return noteDao.getAllNotes();
    }

    public LiveData<List<Note>> rechercherParTitre(String recherche) {
        return noteDao.rechercherParTitre("%" + recherche + "%");
    }

    public LiveData<List<Note>> getFavoris() {
        return noteDao.getFavoris();
    }

    public LiveData<List<Note>> getAllNotesByTitre() {
        return noteDao.getAllNotesByTitre();
    }

    public LiveData<List<Note>> getAllNotesByDateAsc() {
        return noteDao.getAllNotesByDateAsc();
    }

    public void insert(Note note) { executorService.execute(() -> noteDao.insert(note)); }
    public void update(Note note) { executorService.execute(() -> noteDao.update(note)); }
    public void delete(Note note) { executorService.execute(() -> noteDao.delete(note)); }
}