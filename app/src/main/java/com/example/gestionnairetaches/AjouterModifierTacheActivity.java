package com.example.gestionnairetaches;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestionnairetaches.base.TacheDao;
import com.example.gestionnairetaches.modele.Tache;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AjouterModifierTacheActivity extends AppCompatActivity {

    private EditText edtTitre, edtDateEcheance;
    private Spinner spinnerPriorite;
    private CheckBox checkTerminee;
    private Button btnEnregistrer;
    private TacheDao tacheDao;
    private int idTache = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajouter_modifier_tache);

        edtTitre = findViewById(R.id.edtTitre);
        edtDateEcheance = findViewById(R.id.edtDateEcheance);
        spinnerPriorite = findViewById(R.id.spinnerPriorite);
        checkTerminee = findViewById(R.id.checkTermineeForm);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);

        tacheDao = new TacheDao(this);

        configurerSpinnerPriorite();
        configurerDatePicker();

        if (getIntent() != null && getIntent().hasExtra("id_tache")) {
            idTache = getIntent().getIntExtra("id_tache", -1);
            chargerDonneesTache(idTache);
            btnEnregistrer.setText("Modifier");
        }

        btnEnregistrer.setOnClickListener(v -> enregistrerTache());
    }

    private void configurerSpinnerPriorite() {
        String[] priorites = {"Basse", "Moyenne", "Haute"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                priorites
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriorite.setAdapter(adapter);
    }

    private void configurerDatePicker() {
        edtDateEcheance.setOnClickListener(v -> {
            Calendar calendrier = Calendar.getInstance();
            int annee = calendrier.get(Calendar.YEAR);
            int mois = calendrier.get(Calendar.MONTH);
            int jour = calendrier.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        String date = String.format(
                                Locale.getDefault(),
                                "%02d/%02d/%04d",
                                dayOfMonth,
                                (month + 1),
                                year
                        );
                        edtDateEcheance.setText(date);
                    },
                    annee, mois, jour
            );

            // Bloque toutes les dates passées
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

            dialog.show();
        });
    }

    private void chargerDonneesTache(int id) {
        Tache tache = tacheDao.obtenirTacheParId(id);

        if (tache != null) {
            edtTitre.setText(tache.getTitre());
            edtDateEcheance.setText(tache.getDateEcheance());
            checkTerminee.setChecked(tache.isTerminee());

            String[] priorites = {"Basse", "Moyenne", "Haute"};
            for (int i = 0; i < priorites.length; i++) {
                if (priorites[i].equals(tache.getPriorite())) {
                    spinnerPriorite.setSelection(i);
                    break;
                }
            }
        }
    }

    private void enregistrerTache() {
        String titre = edtTitre.getText().toString().trim();
        String priorite = spinnerPriorite.getSelectedItem().toString();
        String dateEcheance = edtDateEcheance.getText().toString().trim();
        boolean terminee = checkTerminee.isChecked();

        if (titre.isEmpty()) {
            edtTitre.setError("Le titre est obligatoire");
            return;
        }

        if (dateEcheance.isEmpty()) {
            edtDateEcheance.setError("La date d'échéance est obligatoire");
            return;
        }

        if (!dateValideEtNonPassee(dateEcheance)) {
            edtDateEcheance.setError("Veuillez choisir une date d'aujourd'hui ou à venir");
            return;
        }

        if (idTache == -1) {
            Tache tache = new Tache(titre, priorite, dateEcheance, terminee);
            long resultat = tacheDao.insererTache(tache);

            if (resultat != -1) {
                Toast.makeText(this, "Tâche ajoutée avec succès", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }
        } else {
            Tache tache = new Tache(idTache, titre, priorite, dateEcheance, terminee);
            int resultat = tacheDao.modifierTache(tache);

            if (resultat > 0) {
                Toast.makeText(this, "Tâche modifiée avec succès", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean dateValideEtNonPassee(String dateStr) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            format.setLenient(false);

            Date dateChoisie = format.parse(dateStr);
            if (dateChoisie == null) {
                return false;
            }

            Calendar aujourdHui = Calendar.getInstance();
            aujourdHui.set(Calendar.HOUR_OF_DAY, 0);
            aujourdHui.set(Calendar.MINUTE, 0);
            aujourdHui.set(Calendar.SECOND, 0);
            aujourdHui.set(Calendar.MILLISECOND, 0);

            Calendar dateSaisie = Calendar.getInstance();
            dateSaisie.setTime(dateChoisie);
            dateSaisie.set(Calendar.HOUR_OF_DAY, 0);
            dateSaisie.set(Calendar.MINUTE, 0);
            dateSaisie.set(Calendar.SECOND, 0);
            dateSaisie.set(Calendar.MILLISECOND, 0);

            return !dateSaisie.before(aujourdHui);
        } catch (ParseException e) {
            return false;
        }
    }
}