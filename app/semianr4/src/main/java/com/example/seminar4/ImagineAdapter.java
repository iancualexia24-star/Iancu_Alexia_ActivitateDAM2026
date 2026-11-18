package com.example.seminar4;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class ImagineAdapter extends BaseAdapter {

    private Context context;
    private int layoutId;
    private List<ImaginiDomeniu> lista;

    public ImagineAdapter(Context context, int layoutId, List<ImaginiDomeniu> lista) {
        this.context = context;
        this.layoutId = layoutId;
        this.lista = lista;
    }

    @Override
    public int getCount() {
        return lista.size();
    }

    @Override
    public Object getItem(int i) {
        return lista.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        View v = LayoutInflater.from(context).inflate(layoutId, viewGroup, false);
        ImageView imagineIV = v.findViewById(R.id.imagineIV);
        TextView textTV = v.findViewById(R.id.textAfisat);

        ImaginiDomeniu item = lista.get(i);
        imagineIV.setImageBitmap(item.getImagine());
        textTV.setText(item.getTextAfisat());

        return v;

    }
}