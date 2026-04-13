package com.example.gestionnairetaches.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestionnairetaches.AjouterModifierTacheActivity;
import com.example.gestionnairetaches.R;
import com.example.gestionnairetaches.base.TacheDao;
import com.example.gestionnairetaches.modele.Tache;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class TacheAdapter extends RecyclerView.Adapter<TacheAdapter.TacheViewHolder> {

    private Context context;
    private List<Tache> listeTaches;
    private TacheDao tacheDao;

    public TacheAdapter(Context context, List<Tache> listeTaches) {
        this.context = context;
        this.listeTaches = listeTaches;
        this.tacheDao = new TacheDao(context);
    }

    public void setListeTaches(List<Tache> listeTaches) {
        this.listeTaches = listeTaches;
        notifyDataSetChanged();
    }

    public Tache getTachePosition(int position) {
        return listeTaches.get(position);
    }

    @NonNull
    @Override
    public TacheViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tache, parent, false);
        return new TacheViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TacheViewHolder holder, int position) {
        Tache tache = listeTaches.get(position);

        holder.txtTitre.setText(tache.getTitre());
        holder.txtPriorite.setText("Priorité : " + tache.getPriorite());

        holder.checkTerminee.setOnCheckedChangeListener(null);
        holder.checkTerminee.setChecked(tache.isTerminee());

        boolean estEnRetard = estTacheEnRetard(tache);

        reinitialiserStyle(holder);

        if (tache.isTerminee()) {
            afficherTacheTerminee(holder, tache);
        } else if (estEnRetard) {
            afficherTacheEnRetard(holder, tache);
        } else {
            afficherTacheEnCours(holder, tache);
        }

        appliquerCouleurPriorite(holder, tache.getPriorite());

        holder.checkTerminee.setOnCheckedChangeListener((buttonView, isChecked) -> {
            tache.setTerminee(isChecked);
            tacheDao.modifierStatutTache(tache.getId(), isChecked);
            notifyItemChanged(holder.getAdapterPosition());
        });

        holder.imgModifier.setOnClickListener(v -> {
            Intent intent = new Intent(context, AjouterModifierTacheActivity.class);
            intent.putExtra("id_tache", tache.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listeTaches.size();
    }

    private void reinitialiserStyle(TacheViewHolder holder) {
        holder.txtTitre.setPaintFlags(holder.txtTitre.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        holder.txtTitre.setTextColor(Color.BLACK);
        holder.txtDate.setTextColor(Color.parseColor("#424242"));
    }

    private void afficherTacheTerminee(TacheViewHolder holder, Tache tache) {
        holder.txtTitre.setPaintFlags(holder.txtTitre.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        holder.txtTitre.setTextColor(Color.parseColor("#616161"));
        holder.layoutTache.setBackgroundColor(Color.parseColor("#E0E0E0"));
        holder.txtDate.setText("Date : " + afficherDate(tache.getDateEcheance()) + "  |  ✅ Terminée");
        holder.txtDate.setTextColor(Color.parseColor("#2E7D32"));
    }

    private void afficherTacheEnRetard(TacheViewHolder holder, Tache tache) {
        holder.layoutTache.setBackgroundColor(Color.parseColor("#FFCDD2"));
        holder.txtDate.setText("Date : " + afficherDate(tache.getDateEcheance()) + "  |  ⏰ En retard");
        holder.txtDate.setTextColor(Color.RED);
    }

    private void afficherTacheEnCours(TacheViewHolder holder, Tache tache) {
        if ("Haute".equalsIgnoreCase(tache.getPriorite())) {
            holder.layoutTache.setBackgroundColor(Color.parseColor("#FFE5E5"));
        } else if ("Moyenne".equalsIgnoreCase(tache.getPriorite())) {
            holder.layoutTache.setBackgroundColor(Color.parseColor("#FFF3E0"));
        } else {
            holder.layoutTache.setBackgroundColor(Color.parseColor("#E8F5E9"));
        }

        holder.txtDate.setText("Date : " + afficherDate(tache.getDateEcheance()) + "  |  📌 En cours");
        holder.txtDate.setTextColor(Color.parseColor("#424242"));
    }

    private void appliquerCouleurPriorite(TacheViewHolder holder, String priorite) {
        if ("Haute".equalsIgnoreCase(priorite)) {
            holder.txtPriorite.setTextColor(Color.RED);
        } else if ("Moyenne".equalsIgnoreCase(priorite)) {
            holder.txtPriorite.setTextColor(Color.parseColor("#E65100"));
        } else {
            holder.txtPriorite.setTextColor(Color.parseColor("#1B5E20"));
        }
    }

    private String afficherDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            return "Non définie";
        }
        return date;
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
        } catch (ParseException e) {
            return false;
        }
    }

    public static class TacheViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitre, txtPriorite, txtDate;
        CheckBox checkTerminee;
        ImageView imgModifier;
        LinearLayout layoutTache;

        public TacheViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitre = itemView.findViewById(R.id.txtTitre);
            txtPriorite = itemView.findViewById(R.id.txtPriorite);
            txtDate = itemView.findViewById(R.id.txtDate);
            checkTerminee = itemView.findViewById(R.id.checkTerminee);
            imgModifier = itemView.findViewById(R.id.imgModifier);
            layoutTache = itemView.findViewById(R.id.layoutTache);
        }
    }
}