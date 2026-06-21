package com.example.myapplication.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.myapplication.data.NoteRepository;
import com.example.myapplication.model.Note;

import java.util.List;

public class NoteViewModel extends AndroidViewModel {

    public static final int TRI_DATE_DESC = 0;
    public static final int TRI_DATE_ASC  = 1;
    public static final int TRI_TITRE     = 2;

    private final NoteRepository repository;

    private final MutableLiveData<String> rechercheLive = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> favorisActif = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> triActif = new MutableLiveData<>(TRI_DATE_DESC);

    public final LiveData<List<Note>> notesFiltrees;

    public NoteViewModel(@NonNull Application application) {
        super(application);
        repository = new NoteRepository(application);

        notesFiltrees = Transformations.switchMap(favorisActif, filtreFavoris -> {
            if (filtreFavoris) {
                return repository.getFavoris();
            } else {
                return Transformations.switchMap(triActif, tri -> {
                    if (tri == TRI_TITRE) {
                        return repository.getAllNotesByTitre();
                    } else if (tri == TRI_DATE_ASC) {
                        return repository.getAllNotesByDateAsc();
                    } else {
                        return Transformations.switchMap(rechercheLive, texte -> {
                            if (texte == null || texte.isEmpty()) {
                                return repository.getAllNotes();
                            } else {
                                return repository.rechercherParTitre(texte);
                            }
                        });
                    }
                });
            }
        });
    }

    public LiveData<List<Note>> getAllNotes() { return repository.getAllNotes(); }

    public void setRecherche(String texte) { rechercheLive.setValue(texte); }
    public void setFavorisActif(boolean actif) { favorisActif.setValue(actif); }
    public void setTri(int tri) { triActif.setValue(tri); }

    public boolean isFavorisActif() {
        return Boolean.TRUE.equals(favorisActif.getValue());
    }

    public void insert(Note note) { repository.insert(note); }
    public void update(Note note) { repository.update(note); }
    public void delete(Note note) { repository.delete(note); }
}