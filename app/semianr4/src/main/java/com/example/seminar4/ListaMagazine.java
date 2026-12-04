
package com.example.seminar4;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ListaMagazine extends AppCompatActivity {

    private static final int CERERE_EDITARE = 2;

    private MagazinAdapter adapter;

    private BazaDateMagazine bazaDate;
    private Executor executor = Executors.newSingleThreadExecutor();
    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lista_magazine);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        ListView lv = findViewById(R.id.listView);

        adapter = new MagazinAdapter(this, MainActivity.magazine);
        lv.setAdapter(adapter);

        bazaDate = Room.databaseBuilder(
                getApplicationContext(),
                BazaDateMagazine.class,
                "magazine.db"
        ).build();

        incarcaMagazine();

        lv.setOnItemClickListener((parent, view, position, id) -> {

            Magazin magazin = adapter.getItem(position);

            executor.execute(() -> {

                Magazin gasit = bazaDate.magazinDAO()
                        .getMagazinDupaId(magazin.id);

                handler.post(() -> {
                    if (gasit != null) {
                        Intent intent = new Intent(
                                ListaMagazine.this,
                                Adauga_Produs.class
                        );

                        intent.putExtra("magazin", gasit);

                        startActivityForResult(
                                intent, CERERE_EDITARE
                        );
                    }
                });
            });
        });

        lv.setOnItemLongClickListener((parent, view, position, id) -> {

            Magazin magazin = adapter.getItem(position);

            new AlertDialog.Builder(this)
                    .setMessage("Stergi magazinul " + magazin.nume + "?")
                    .setPositiveButton("Da", (dialog, which) -> {

                        executor.execute(() -> {

                            bazaDate.magazinDAO()
                                    .stergeMagazin(magazin);

                            handler.post(this::incarcaMagazine);
                        });
                    })
                    .setNegativeButton("Nu", null)
                    .show();

            return true;
        });
    }

    private void incarcaMagazine() {

        executor.execute(() -> {

            List<Magazin> dinBaza = bazaDate.magazinDAO()
                    .getToateMagazinele();

            int total = bazaDate.magazinDAO()
                    .getNumarMagazine();

            int deschise = bazaDate.magazinDAO()
                    .getMagazineDeschise().size();

            handler.post(() -> {

                MainActivity.magazine.clear();
                MainActivity.magazine.addAll(dinBaza);

                adapter.notifyDataSetChanged();

                Toast.makeText(
                        this,
                        "Magazine: " + total + " | Deschise: " + deschise,
                        Toast.LENGTH_SHORT
                ).show();
            });
        });
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CERERE_EDITARE
                && resultCode == RESULT_OK) {

            incarcaMagazine();
        }
    }

    public void inapoi(View view) {
        finish();
    }
}
