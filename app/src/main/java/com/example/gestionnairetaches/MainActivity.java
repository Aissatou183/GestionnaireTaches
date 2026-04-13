package com.example.gestionnairetaches;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestionnairetaches.adapter.TacheAdapter;
import com.example.gestionnairetaches.base.TacheDao;
import com.example.gestionnairetaches.modele.Tache;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewTaches;
    private TacheAdapter tacheAdapter;
    private TacheDao tacheDao;
    private Spinner spinnerFiltre, spinnerTri;
    private EditText edtRecherche;
    private TextView txtAucuneTache;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerViewTaches = findViewById(R.id.recyclerViewTaches);
        spinnerFiltre = findViewById(R.id.spinnerFiltre);
        spinnerTri = findViewById(R.id.spinnerTri);
        edtRecherche = findViewById(R.id.edtRecherche);
        txtAucuneTache = findViewById(R.id.txtAucuneTache);
        FloatingActionButton fabAjouter = findViewById(R.id.fabAjouter);

        tacheDao = new TacheDao(this);

        recyclerViewTaches.setLayoutManager(new LinearLayoutManager(this));
        tacheAdapter = new TacheAdapter(this, new ArrayList<>());
        recyclerViewTaches.setAdapter(tacheAdapter);

        configurerSpinnerFiltre();
        configurerSpinnerTri();
        configurerRecherche();
        configurerSwipeSuppression();
        chargerTachesSelonOptions();

        fabAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AjouterModifierTacheActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerTachesSelonOptions();
    }

    private void configurerSpinnerFiltre() {
        String[] filtres = {"Toutes", "En cours", "Terminées", "En retard"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filtres
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltre.setAdapter(adapter);

        spinnerFiltre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                chargerTachesSelonOptions();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void configurerSpinnerTri() {
        String[] tris = {
                "Aucun tri",
                "Priorité haute d'abord",
                "Priorité basse d'abord",
                "Titre A-Z",
                "Titre Z-A"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                tris
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTri.setAdapter(adapter);

        spinnerTri.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                chargerTachesSelonOptions();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void configurerRecherche() {
        edtRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                chargerTachesSelonOptions();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void chargerTachesSelonOptions() {
        String filtre = spinnerFiltre.getSelectedItem() != null
                ? spinnerFiltre.getSelectedItem().toString()
                : "Toutes";

        String tri = spinnerTri.getSelectedItem() != null
                ? spinnerTri.getSelectedItem().toString()
                : "Aucun tri";

        String recherche = edtRecherche.getText().toString().trim().toLowerCase();

        List<Tache> liste = new ArrayList<>(tacheDao.obtenirToutesLesTaches());

        // Filtre par statut
        if ("En cours".equals(filtre)) {
            List<Tache> temp = new ArrayList<>();
            for (Tache t : liste) {
                if (!t.isTerminee() && !estTacheEnRetard(t)) {
                    temp.add(t);
                }
            }
            liste = temp;
        } else if ("Terminées".equals(filtre)) {
            List<Tache> temp = new ArrayList<>();
            for (Tache t : liste) {
                if (t.isTerminee()) {
                    temp.add(t);
                }
            }
            liste = temp;
        } else if ("En retard".equals(filtre)) {
            List<Tache> temp = new ArrayList<>();
            for (Tache t : liste) {
                if (estTacheEnRetard(t)) {
                    temp.add(t);
                }
            }
            liste = temp;
        }

        // Recherche par titre
        if (!recherche.isEmpty()) {
            List<Tache> listeFiltree = new ArrayList<>();
            for (Tache t : liste) {
                if (t.getTitre() != null &&
                        t.getTitre().toLowerCase().contains(recherche)) {
                    listeFiltree.add(t);
                }
            }
            liste = listeFiltree;
        }

        appliquerTri(liste, tri);

        tacheAdapter.setListeTaches(liste);

        if (liste.isEmpty()) {
            txtAucuneTache.setVisibility(View.VISIBLE);
            recyclerViewTaches.setVisibility(View.GONE);
        } else {
            txtAucuneTache.setVisibility(View.GONE);
            recyclerViewTaches.setVisibility(View.VISIBLE);
        }
    }

    private void appliquerTri(List<Tache> liste, String tri) {
        switch (tri) {
            case "Priorité haute d'abord":
                Collections.sort(liste,
                        (t1, t2) -> valeurPriorite(t2.getPriorite()) - valeurPriorite(t1.getPriorite()));
                break;

            case "Priorité basse d'abord":
                Collections.sort(liste,
                        Comparator.comparingInt(t -> valeurPriorite(t.getPriorite())));
                break;

            case "Titre A-Z":
                Collections.sort(liste,
                        (t1, t2) -> t1.getTitre().compareToIgnoreCase(t2.getTitre()));
                break;

            case "Titre Z-A":
                Collections.sort(liste,
                        (t1, t2) -> t2.getTitre().compareToIgnoreCase(t1.getTitre()));
                break;
        }
    }

    private int valeurPriorite(String priorite) {
        if ("Haute".equalsIgnoreCase(priorite)) return 3;
        if ("Moyenne".equalsIgnoreCase(priorite)) return 2;
        return 1;
    }

    private boolean estTacheEnRetard(Tache tache) {
        if (tache == null || tache.isTerminee()) {
            return false;
        }

        String dateStr = tache.getDateEcheance();
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return false;
        }

        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            format.setLenient(false);

            java.util.Date dateEcheance = format.parse(dateStr);
            if (dateEcheance == null) {
                return false;
            }

            Calendar aujourdHui = Calendar.getInstance();
            aujourdHui.set(Calendar.HOUR_OF_DAY, 0);
            aujourdHui.set(Calendar.MINUTE, 0);
            aujourdHui.set(Calendar.SECOND, 0);
            aujourdHui.set(Calendar.MILLISECOND, 0);

            Calendar echeance = Calendar.getInstance();
            echeance.setTime(dateEcheance);
            echeance.set(Calendar.HOUR_OF_DAY, 0);
            echeance.set(Calendar.MINUTE, 0);
            echeance.set(Calendar.SECOND, 0);
            echeance.set(Calendar.MILLISECOND, 0);

            return echeance.before(aujourdHui);
        } catch (Exception e) {
            return false;
        }
    }

    private void configurerSwipeSuppression() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT
        ) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Tache tache = tacheAdapter.getTachePosition(position);

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Confirmation")
                        .setMessage("Voulez-vous vraiment supprimer cette tâche ?")
                        .setPositiveButton("Oui", (dialog, which) -> {
                            tacheDao.supprimerTache(tache.getId());
                            chargerTachesSelonOptions();
                        })
                        .setNegativeButton("Non", (dialog, which) -> {
                            tacheAdapter.notifyItemChanged(position);
                            dialog.dismiss();
                        })
                        .setCancelable(false)
                        .show();
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerViewTaches);
    }
}