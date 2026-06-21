package com.example.myapplication;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.model.Note;
import com.example.myapplication.ui.NoteActivity;
import com.example.myapplication.ui.NoteAdapter;
import com.example.myapplication.viewmodel.NoteViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity
        implements NoteAdapter.OnNoteInteractionListener {

    private NoteViewModel noteViewModel;
    private NoteAdapter adapter;
    private TextView compteurNotes;
    private TextView messageVide;
    private Button boutonFavoris;
    private Button boutonTheme;
    private boolean estModeNuit = false;
    private RecyclerView recyclerView;
    private String dernierTexteRecherche = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View racine = findViewById(R.id.main_container);
        int paddingBase = (int) (12 * getResources().getDisplayMetrics().density);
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

        recyclerView = findViewById(R.id.recycler_notes);
        compteurNotes = findViewById(R.id.compteur_notes);
        messageVide = findViewById(R.id.message_vide);
        boutonFavoris = findViewById(R.id.bouton_favoris);
        boutonTheme = findViewById(R.id.bouton_theme);
        SearchView searchView = findViewById(R.id.recherche);

        int modeNuit = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        estModeNuit = (modeNuit == Configuration.UI_MODE_NIGHT_YES);
        boutonTheme.setText(estModeNuit ? "☀️" : "🌙");

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(this);
        recyclerView.setAdapter(adapter);

        noteViewModel = new ViewModelProvider(this).get(NoteViewModel.class);

        noteViewModel.notesFiltrees.observe(this, notes -> {
            adapter.setNotes(notes);
            compteurNotes.setText(notes.size() + " note(s)");

            if (notes.isEmpty()) {
                messageVide.setVisibility(View.VISIBLE);
                if (noteViewModel.isFavorisActif()) {
                    messageVide.setText("Aucune note favorite");
                } else if (dernierTexteRecherche != null && !dernierTexteRecherche.isEmpty()) {
                    messageVide.setText("Aucun résultat pour \"" + dernierTexteRecherche + "\"");
                } else {
                    messageVide.setText("Aucune note pour l'instant");
                }
            } else {
                messageVide.setVisibility(View.GONE);
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                dernierTexteRecherche = newText;
                noteViewModel.setRecherche(newText);
                return true;
            }
        });

        boutonFavoris.setOnClickListener(v -> {
            boolean nouvelEtat = !noteViewModel.isFavorisActif();
            noteViewModel.setFavorisActif(nouvelEtat);
            boutonFavoris.setTextColor(nouvelEtat ? Color.WHITE : Color.BLACK);
            boutonFavoris.setBackgroundColor(
                    nouvelEtat ? Color.BLACK : Color.TRANSPARENT);
        });

        boutonFavoris.setOnLongClickListener(v -> {
            afficherMenuTri();
            return true;
        });

        boutonTheme.setOnClickListener(v -> {
            estModeNuit = !estModeNuit;
            boutonTheme.setText(estModeNuit ? "☀️" : "🌙");
            AppCompatDelegate.setDefaultNightMode(
                    estModeNuit
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        configurerFab();
        configurerSwipeSuppression();
    }

    private void configurerSwipeSuppression() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;

                Note noteSupprimee = adapter.getNoteAt(position);
                noteViewModel.delete(noteSupprimee);

                Snackbar.make(recyclerView, "Note supprimée", Snackbar.LENGTH_LONG)
                        .setAction("Annuler", v -> noteViewModel.insert(noteSupprimee))
                        .show();
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY, int actionState,
                                    boolean isCurrentlyActive) {

                View itemView = viewHolder.itemView;
                Paint paint = new Paint();
                paint.setColor(Color.parseColor("#EB5757"));

                RectF fond;
                if (dX > 0) {
                    fond = new RectF(itemView.getLeft(), itemView.getTop(),
                            dX, itemView.getBottom());
                } else {
                    fond = new RectF(itemView.getRight() + dX, itemView.getTop(),
                            itemView.getRight(), itemView.getBottom());
                }

                float rayon = 12 * recyclerView.getResources().getDisplayMetrics().density;
                c.drawRoundRect(fond, rayon, rayon, paint);

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    private void configurerFab() {
        FloatingActionButton fab = findViewById(R.id.fab_ajouter);

        String[] couleurs = {
                "#219653", "#EB5757", "#2F80ED",
                "#F2C94C", "#F2994A", "#828282"
        };

        fab.setOnClickListener(v -> {
            LinearLayout conteneur = new LinearLayout(this);
            conteneur.setOrientation(LinearLayout.VERTICAL);
            conteneur.setPadding(16, 16, 16, 16);

            PopupWindow[] popupRef = new PopupWindow[1];

            for (String couleur : couleurs) {
                View bulle = new View(this);
                int taille = (int) (48 * getResources().getDisplayMetrics().density);
                int marge  = (int) (8  * getResources().getDisplayMetrics().density);
                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(taille, taille);
                params.setMargins(0, marge, 0, marge);
                bulle.setLayoutParams(params);

                GradientDrawable cercle = new GradientDrawable();
                cercle.setShape(GradientDrawable.OVAL);
                cercle.setColor(Color.parseColor(couleur));
                bulle.setBackground(cercle);

                bulle.setOnClickListener(click -> {
                    if (popupRef[0] != null) popupRef[0].dismiss();
                    ouvrirCreation(couleur);
                });

                conteneur.addView(bulle);
            }

            popupRef[0] = new PopupWindow(
                    conteneur,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    true
            );
            popupRef[0].setBackgroundDrawable(
                    getDrawable(android.R.drawable.dialog_holo_light_frame)
            );
            popupRef[0].showAsDropDown(fab, -20, -700, Gravity.END);
        });
    }

    private void ouvrirCreation(String couleur) {
        Intent intent = new Intent(this, NoteActivity.class);
        intent.putExtra(NoteActivity.CLE_COULEUR, couleur);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void afficherMenuTri() {
        String[] options = {
                "Plus récent en premier",
                "Plus ancien en premier",
                "Alphabétique (A → Z)"
        };
        new AlertDialog.Builder(this)
                .setTitle("Trier les notes")
                .setItems(options, (dialog, which) -> {
                    noteViewModel.setFavorisActif(false);
                    boutonFavoris.setBackgroundColor(Color.TRANSPARENT);
                    boutonFavoris.setTextColor(Color.BLACK);
                    noteViewModel.setTri(which);
                })
                .show();
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(this, NoteActivity.class);
        intent.putExtra(NoteActivity.CLE_NOTE_ID, note.getId());
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void onNoteDoubleClick(Note note) {
        note.setFavorite(!note.isFavorite());
        noteViewModel.update(note);
    }

    @Override
    public void onNoteLongClick(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la note")
                .setMessage("Voulez-vous supprimer \""
                        + note.getTitre() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) ->
                        noteViewModel.delete(note))
                .setNegativeButton("Annuler", null)
                .show();
    }

    @Override
    public void onNoteShare(Note note) {
        String texteAPartager = note.getTitre() + "\n\n" + note.getContenu();

        Intent intentPartage = new Intent(Intent.ACTION_SEND);
        intentPartage.setType("text/plain");
        intentPartage.putExtra(Intent.EXTRA_SUBJECT, note.getTitre());
        intentPartage.putExtra(Intent.EXTRA_TEXT, texteAPartager);

        startActivity(Intent.createChooser(intentPartage, "Partager la note via"));
    }
}