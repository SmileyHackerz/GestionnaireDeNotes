package com.example.myapplication.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.myapplication.model.Note;

import java.util.List;

@Dao
public interface NoteDao {

    @Insert
    void insert(Note note);

    @Update
    void update(Note note);

    @Delete
    void delete(Note note);

    @Query("SELECT * FROM notes ORDER BY date_creation DESC")
    LiveData<List<Note>> getAllNotes();

    @Query("SELECT * FROM notes WHERE titre LIKE :recherche ORDER BY date_creation DESC")
    LiveData<List<Note>> rechercherParTitre(String recherche);

    @Query("SELECT * FROM notes WHERE favorite = 1 ORDER BY date_creation DESC")
    LiveData<List<Note>> getFavoris();

    @Query("SELECT * FROM notes ORDER BY titre ASC")
    LiveData<List<Note>> getAllNotesByTitre();

    @Query("SELECT * FROM notes ORDER BY date_creation ASC")
    LiveData<List<Note>> getAllNotesByDateAsc();
}