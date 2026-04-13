package com.example.gestionnairetaches.base;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BaseDeDonneesHelper extends SQLiteOpenHelper {

    public static final String NOM_BD = "gestionnaire_taches.db";
    public static final int VERSION_BD = 1;

    public static final String TABLE_TACHES = "taches";
    public static final String COL_ID = "id";
    public static final String COL_TITRE = "titre";
    public static final String COL_PRIORITE = "priorite";
    public static final String COL_DATE_ECHEANCE = "date_echeance";
    public static final String COL_TERMINEE = "terminee";

    public BaseDeDonneesHelper(Context context) {
        super(context, NOM_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String requete = "CREATE TABLE " + TABLE_TACHES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITRE + " TEXT NOT NULL, "
                + COL_PRIORITE + " TEXT NOT NULL, "
                + COL_DATE_ECHEANCE + " TEXT, "
                + COL_TERMINEE + " INTEGER DEFAULT 0"
                + ")";
        db.execSQL(requete);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TACHES);
        onCreate(db);
    }
}