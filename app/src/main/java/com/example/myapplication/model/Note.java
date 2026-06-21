package com.example.myapplication.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class Note {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String titre;
    private String contenu;

    @ColumnInfo(name = "couleur_hex")
    private String couleurHex;

    @ColumnInfo(name = "date_creation")
    private long dateCreation;

    private boolean favorite;

    public Note(String titre, String contenu, String couleurHex,
                long dateCreation, boolean favorite) {
        this.titre = titre;
        this.contenu = contenu;
        this.couleurHex = couleurHex;
        this.dateCreation = dateCreation;
        this.favorite = favorite;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getCouleurHex() { return couleurHex; }
    public void setCouleurHex(String couleurHex) { this.couleurHex = couleurHex; }

    public long getDateCreation() { return dateCreation; }
    public void setDateCreation(long dateCreation) { this.dateCreation = dateCreation; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
}