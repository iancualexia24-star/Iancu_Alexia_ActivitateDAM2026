
package com.example.seminar4;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.room.Room;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Adauga_Produs extends AppCompatActivity {

    private EditText numeET;
    private EditText adresaET;
    private CheckBox deschisCB;
    private RadioGroup categorieRG;
    private Spinner tipSpinner;
    private RatingBar ratingBar;
    private SwitchCompat livrareSwitch;

    private Magazin magazinDeModificat;

    private BazaDateMagazine bazaDate;
    private Executor executor = Executors.newSingleThreadExecutor();
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adauga_produs);

        bazaDate = Room.databaseBuilder(
                getApplicationContext(),
                BazaDateMagazine.class,
                "magazine.db"
        ).build();

        numeET = findViewById(R.id.nume_ET);
        adresaET = findViewById(R.id.adresa_ET);
        deschisCB = findViewById(R.id.eValabil_CB);
        categorieRG = findViewById(R.id.rgCategorie);
        tipSpinner = findViewById(R.id.spTip);
        ratingBar = findViewById(R.id.ratingMagazin);
        livrareSwitch = findViewById(R.id.switchLivrare);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.tipuri_magazin,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        tipSpinner.setAdapter(adapter);

        magazinDeModificat = getIntent().getParcelableExtra("magazin");

        if (magazinDeModificat != null) {
            numeET.setText(magazinDeModificat.nume);
            adresaET.setText(magazinDeModificat.adresa);
            deschisCB.setChecked(magazinDeModificat.deschis);

            if (getString(R.string.cat_books).equals(
                    magazinDeModificat.categorie)) {
                categorieRG.check(R.id.rbCarti);
            } else {
                categorieRG.check(R.id.rbAlimentar);
            }

            for (int i = 0; i < tipSpinner.getCount(); i++) {
                if (tipSpinner.getItemAtPosition(i).toString()
                        .equals(magazinDeModificat.tip)) {
                    tipSpinner.setSelection(i);
                    break;
                }
            }

            ratingBar.setRating(magazinDeModificat.rating);
            livrareSwitch.setChecked(magazinDeModificat.livrare);
        }
    }

    public void culegeDate(View view) {

        String nume = numeET.getText().toString().trim();
        String adresa = adresaET.getText().toString().trim();

        if (nume.isEmpty()) {
            numeET.setError(getString(R.string.error_name));
            return;
        }

        if (adresa.isEmpty()) {
            adresaET.setError(getString(R.string.error_address));
            return;
        }

        Magazin magazin = magazinDeModificat != null
                ? magazinDeModificat
                : new Magazin();

        magazin.nume = nume;
        magazin.adresa = adresa;
        magazin.deschis = deschisCB.isChecked();

        magazin.categorie =
                categorieRG.getCheckedRadioButtonId() == R.id.rbCarti
                        ? getString(R.string.cat_books)
                        : getString(R.string.cat_food);

        magazin.tip = tipSpinner.getSelectedItem().toString();
        magazin.rating = ratingBar.getRating();
        magazin.livrare = livrareSwitch.isChecked();

        executor.execute(new Runnable() {
            @Override
            public void run() {

                if (magazinDeModificat != null) {

                    bazaDate.magazinDAO().modificaMagazin(magazin);

                } else {

                    long idGenerat = bazaDate.magazinDAO()
                            .adaugaMagazin(magazin);

                    magazin.id = idGenerat;
                }

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        trimiteRezultat(magazin);
                    }
                });
            }
        });
    }

    private void trimiteRezultat(Magazin magazin) {
        Intent rezultat = new Intent();
        rezultat.putExtra("magazin", magazin);
        setResult(RESULT_OK, rezultat);
        finish();
    }
}
