package com.example.gestionnairetaches.modele;

public class Tache {
    private int id;
    private String titre;
    private String priorite;
    private String dateEcheance;
    private boolean terminee;

    public Tache() {
    }

    public Tache(int id, String titre, String priorite, String dateEcheance, boolean terminee) {
        this.id = id;
        this.titre = titre;
        this.priorite = priorite;
        this.dateEcheance = dateEcheance;
        this.terminee = terminee;
    }

    public Tache(String titre, String priorite, String dateEcheance, boolean terminee) {
        this.titre = titre;
        this.priorite = priorite;
        this.dateEcheance = dateEcheance;
        this.terminee = terminee;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getPriorite() {
        return priorite;
    }

    public void setPriorite(String priorite) {
        this.priorite = priorite;
    }

    public String getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(String dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public boolean isTerminee() {
        return terminee;
    }

    public void setTerminee(boolean terminee) {
        this.terminee = terminee;
    }
}