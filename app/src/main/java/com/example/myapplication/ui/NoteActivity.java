package com.example.myapplication.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;
import com.example.myapplication.model.Note;
import com.example.myapplication.viewmodel.NoteViewModel;
import com.google.android.material.card.MaterialCardView;

public class NoteActivity extends AppCompatActivity {

    public static final String CLE_NOTE_ID = "note_id";
    public static final String CLE_COULEUR = "couleur_hex";

    private EditText champTitre;
    private EditText champContenu;
    private MaterialCardView carteFormulaire;
    private Button boutonAction;
    private NoteViewModel noteViewModel;

    private String couleurChoisie;
    private Note noteAModifier = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        // Pousser le contenu sous la barre de statut (batterie, heure...)
        View racine = findViewById(R.id.note_container);
        int paddingBase = (int) (16 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(racine, (v, insets) -> {
            Insets barresSysteme = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    paddingBase + barresSysteme.left,
                    paddingBase + barresSysteme.top,
                    paddingBase + barresSysteme.right,
                    paddingBase + barresSysteme.bottom
            );
            return insets;
        });

        champTitre = findViewById(R.id.champ_titre);
        champContenu = findViewById(R.id.champ_contenu);
        carteFormulaire = findViewById(R.id.carte_formulaire);
        boutonAction = findViewById(R.id.bouton_action);

        noteViewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        Intent intent = getIntent();
        couleurChoisie = intent.getStringExtra(CLE_COULEUR);
        if (couleurChoisie == null) couleurChoisie = "#219653";

        carteFormulaire.setCardBackgroundColor(Color.parseColor(couleurChoisie));

        int noteId = intent.getIntExtra(CLE_NOTE_ID, -1);
        if (noteId != -1) {
            boutonAction.setText("Modifier");
            noteViewModel.getAllNotes().observe(this, notes -> {
                for (Note n : notes) {
                    if (n.getId() == noteId) {
                        noteAModifier = n;
                        champTitre.setText(n.getTitre());
                        champContenu.setText(n.getContenu());
                        couleurChoisie = n.getCouleurHex();
                        carteFormulaire.setCardBackgroundColor(
                                Color.parseColor(couleurChoisie));
                        break;
                    }
                }
            });
        }

        boutonAction.setOnClickListener(v -> sauvegarder());

        champTitre.post(() -> {
            champTitre.requestFocus();
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(champTitre, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    private void sauvegarder() {
        String titre = champTitre.getText().toString().trim();
        String contenu = champContenu.getText().toString().trim();

        if (titre.isEmpty()) {
            Toast.makeText(this,
                    "Le titre ne peut pas être vide",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (noteAModifier == null) {
            Note nouvelleNote = new Note(
                    titre,
                    contenu,
                    couleurChoisie,
                    System.currentTimeMillis(),
                    false
            );
            noteViewModel.insert(nouvelleNote);
        } else {
            noteAModifier.setTitre(titre);
            noteAModifier.setContenu(contenu);
            noteAModifier.setCouleurHex(couleurChoisie);
            noteViewModel.update(noteAModifier);
        }

        finish();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}