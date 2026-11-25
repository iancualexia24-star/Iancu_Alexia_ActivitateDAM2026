package com.example.seminar9;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Vreme extends AppCompatActivity {

    String apiKey = "zpka_ddf413dbe2ba4553935715c052a2ee53_3b5e34b9";

    EditText editOras;
    Spinner spinner;
    Button buton;
    TextView textView;

    Executor executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vreme);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editOras = findViewById(R.id.editOras);
        spinner = findViewById(R.id.spinner);
        buton = findViewById(R.id.buton);
        textView = findViewById(R.id.textView);

        String[] valori = {"1 zi", "5 zile"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, valori);
        spinner.setAdapter(adapter);

        buton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String oras = editOras.getText().toString();
                String metoda = "1day";
                if (spinner.getSelectedItemPosition() == 1) {
                    metoda = "5day";
                }
                String metodaFinala = metoda;

                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        String link = "https://dataservice.accuweather.com/locations/v1/cities/search?apikey=" + apiKey + "&q=" + oras;
                        try {
                            URL url = new URL(link);
                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                            StringBuilder builder = new StringBuilder("");
                            String linie;
                            while ((linie = reader.readLine()) != null) {
                                builder.append(linie);
                            }

                            JSONArray vector = new JSONArray(builder.toString());
                            JSONObject obiect = vector.getJSONObject(0);
                            String cheieOras = obiect.getString("Key");
                            Log.d("cheie", cheieOras);

                            String link2 = "https://dataservice.accuweather.com/forecasts/v1/daily/" + metodaFinala + "/" + cheieOras + "?apikey=" + apiKey + "&metric=true";
                            URL url2 = new URL(link2);
                            HttpURLConnection conn2 = (HttpURLConnection) url2.openConnection();
                            BufferedReader reader2 = new BufferedReader(new InputStreamReader(conn2.getInputStream()));
                            StringBuilder builder2 = new StringBuilder("");
                            String linie2;
                            while ((linie2 = reader2.readLine()) != null) {
                                builder2.append(linie2);
                            }

                            JSONObject obiect2 = new JSONObject(builder2.toString());
                            JSONArray zile = obiect2.getJSONArray("DailyForecasts");
                            String rezultat = "Cheie: " + cheieOras + "\n";
                            for (int i = 0; i < zile.length(); i++) {
                                JSONObject temperatura = zile.getJSONObject(i).getJSONObject("Temperature");
                                double min = temperatura.getJSONObject("Minimum").getDouble("Value");
                                double max = temperatura.getJSONObject("Maximum").getDouble("Value");
                                rezultat = rezultat + "Ziua " + (i + 1) + ": min " + min + ", max " + max + "\n";
                            }
                            String rezultatFinal = rezultat;

                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    textView.setText(rezultatFinal);
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }
}