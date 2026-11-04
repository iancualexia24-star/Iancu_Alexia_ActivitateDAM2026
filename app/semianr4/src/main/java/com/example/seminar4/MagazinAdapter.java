package com.example.seminar4;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class MagazinAdapter extends BaseAdapter {

    private final List<Magazin> magazine;
    private final LayoutInflater inflater;

    public MagazinAdapter(Context context, List<Magazin> magazine) {
        this.magazine = magazine;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return magazine.size();
    }

    @Override
    public Magazin getItem(int position) {
        return magazine.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View rand = convertView;
        ViewHolder holder;

        if (rand == null)
        {
            rand = inflater.inflate(R.layout.rand_magazin, parent, false);
            holder = new ViewHolder();
            holder.nume = rand.findViewById(R.id.tvNumeMagazin);
            holder.adresa = rand.findViewById(R.id.tvAdresaMagazin);
            holder.detalii = rand.findViewById(R.id.tvDetaliiMagazin);
            holder.status = rand.findViewById(R.id.tvStatusMagazin);
            rand.setTag(holder);
        } else {
            holder = (ViewHolder) rand.getTag();
        }

        Magazin magazin = getItem(position);

        holder.nume.setText(magazin.nume);
        holder.adresa.setText(magazin.adresa);
        holder.detalii.setText(magazin.categorie + " - " + magazin.tip + " - Rating: " + magazin.rating + "/5"
        );
        holder.status.setText(
                (magazin.deschis ? "Deschis" : "Închis") + " - Livrare " + (magazin.livrare ? "disponibilă" : "indisponibilă")
        );

        return rand;
    }

    private static class ViewHolder {
        TextView nume;
        TextView adresa;
        TextView detalii;
        TextView status;
    }
}