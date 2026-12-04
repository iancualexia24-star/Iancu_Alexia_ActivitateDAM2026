package com.example.seminar4;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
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
    private int pozitieSelectata = AdapterView.INVALID_POSITION;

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

        bazaDate = Room.databaseBuilder(getApplicationContext(), BazaDateMagazine.class, "magazine.db")
                .build();

        executor.execute(new Runnable() {
            @Override
            public void run() {
                List<Magazin> dinBaza = bazaDate.magazinDAO().getToateMagazinele();

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        MainActivity.magazine.clear();
                        MainActivity.magazine.addAll(dinBaza);
                        adapter.notifyDataSetChanged();
                    }
                });
            }
        });

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {

                pozitieSelectata = position;
                Magazin magazin = MainActivity.magazine.get(position);

                Intent intent = new Intent(
                        ListaMagazine.this,
                        Adauga_Produs.class
                );
                intent.putExtra("magazin", magazin);

                startActivityForResult(intent, CERERE_EDITARE);
            }
        });

        lv.setOnItemLongClickListener(
                new AdapterView.OnItemLongClickListener() {
                    @Override
                    public boolean onItemLongClick(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        MainActivity.magazine.remove(position);
                        adapter.notifyDataSetChanged();
                        return true;
                    }
                }
        );
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == CERERE_EDITARE
                && resultCode == RESULT_OK
                && data != null
                && pozitieSelectata >= 0
                && pozitieSelectata < MainActivity.magazine.size()) {

            Magazin magazinEditat = data.getParcelableExtra("magazin");

            if (magazinEditat != null) {
                Magazin magazinDinLista =
                        MainActivity.magazine.get(pozitieSelectata);

                magazinDinLista.copiazaDate(magazinEditat);
                adapter.notifyDataSetChanged();
            }
        }

        pozitieSelectata = AdapterView.INVALID_POSITION;
    }

    public void inapoi(View view) {
        finish();
    }
}