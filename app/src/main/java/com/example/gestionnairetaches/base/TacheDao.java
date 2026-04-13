package com.example.gestionnairetaches.base;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.gestionnairetaches.modele.Tache;

import java.util.ArrayList;
import java.util.List;

public class TacheDao {

    private final BaseDeDonneesHelper helper;

    public TacheDao(Context context) {
        helper = new BaseDeDonneesHelper(context);
    }

    public long insererTache(Tache tache) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues valeurs = new ContentValues();
        valeurs.put(BaseDeDonneesHelper.COL_TITRE, tache.getTitre());
        valeurs.put(BaseDeDonneesHelper.COL_PRIORITE, tache.getPriorite());
        valeurs.put(BaseDeDonneesHelper.COL_DATE_ECHEANCE, tache.getDateEcheance());
        valeurs.put(BaseDeDonneesHelper.COL_TERMINEE, tache.isTerminee() ? 1 : 0);

        long resultat = db.insert(BaseDeDonneesHelper.TABLE_TACHES, null, valeurs);
        db.close();
        return resultat;
    }

    public List<Tache> obtenirToutesLesTaches() {
        List<Tache> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor curseur = db.query(
                BaseDeDonneesHelper.TABLE_TACHES,
                null,
                null,
                null,
                null,
                null,
                BaseDeDonneesHelper.COL_ID + " DESC"
        );

        if (curseur.moveToFirst()) {
            do {
                Tache tache = new Tache();
                tache.setId(curseur.getInt(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_ID)));
                tache.setTitre(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_TITRE)));
                tache.setPriorite(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_PRIORITE)));
                tache.setDateEcheance(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_DATE_ECHEANCE)));
                tache.setTerminee(curseur.getInt(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_TERMINEE)) == 1);
                liste.add(tache);
            } while (curseur.moveToNext());
        }

        curseur.close();
        db.close();
        return liste;
    }

    public List<Tache> obtenirTachesParStatut(String filtre) {
        List<Tache> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        String selection = null;
        String[] selectionArgs = null;

        if (filtre.equals("En cours")) {
            selection = BaseDeDonneesHelper.COL_TERMINEE + "=?";
            selectionArgs = new String[]{"0"};
        } else if (filtre.equals("Terminées")) {
            selection = BaseDeDonneesHelper.COL_TERMINEE + "=?";
            selectionArgs = new String[]{"1"};
        }

        Cursor curseur = db.query(
                BaseDeDonneesHelper.TABLE_TACHES,
                null,
                selection,
                selectionArgs,
                null,
                null,
                BaseDeDonneesHelper.COL_ID + " DESC"
        );

        if (curseur.moveToFirst()) {
            do {
                Tache tache = new Tache();
                tache.setId(curseur.getInt(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_ID)));
                tache.setTitre(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_TITRE)));
                tache.setPriorite(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_PRIORITE)));
                tache.setDateEcheance(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_DATE_ECHEANCE)));
                tache.setTerminee(curseur.getInt(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_TERMINEE)) == 1);
                liste.add(tache);
            } while (curseur.moveToNext());
        }

        curseur.close();
        db.close();
        return liste;
    }

    public Tache obtenirTacheParId(int id) {
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor curseur = db.query(
                BaseDeDonneesHelper.TABLE_TACHES,
                null,
                BaseDeDonneesHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        Tache tache = null;

        if (curseur.moveToFirst()) {
            tache = new Tache();
            tache.setId(curseur.getInt(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_ID)));
            tache.setTitre(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_TITRE)));
            tache.setPriorite(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_PRIORITE)));
            tache.setDateEcheance(curseur.getString(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_DATE_ECHEANCE)));
            tache.setTerminee(curseur.getInt(curseur.getColumnIndexOrThrow(BaseDeDonneesHelper.COL_TERMINEE)) == 1);
        }

        curseur.close();
        db.close();
        return tache;
    }

    public int modifierTache(Tache tache) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues valeurs = new ContentValues();
        valeurs.put(BaseDeDonneesHelper.COL_TITRE, tache.getTitre());
        valeurs.put(BaseDeDonneesHelper.COL_PRIORITE, tache.getPriorite());
        valeurs.put(BaseDeDonneesHelper.COL_DATE_ECHEANCE, tache.getDateEcheance());
        valeurs.put(BaseDeDonneesHelper.COL_TERMINEE, tache.isTerminee() ? 1 : 0);

        int resultat = db.update(
                BaseDeDonneesHelper.TABLE_TACHES,
                valeurs,
                BaseDeDonneesHelper.COL_ID + "=?",
                new String[]{String.valueOf(tache.getId())}
        );

        db.close();
        return resultat;
    }

    public int modifierStatutTache(int id, boolean terminee) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues valeurs = new ContentValues();
        valeurs.put(BaseDeDonneesHelper.COL_TERMINEE, terminee ? 1 : 0);

        int resultat = db.update(
                BaseDeDonneesHelper.TABLE_TACHES,
                valeurs,
                BaseDeDonneesHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return resultat;
    }

    public int supprimerTache(int id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int resultat = db.delete(
                BaseDeDonneesHelper.TABLE_TACHES,
                BaseDeDonneesHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return resultat;
    }
}