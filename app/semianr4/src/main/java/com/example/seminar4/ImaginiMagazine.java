package com.example.seminar4;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ImaginiMagazine extends AppCompatActivity {

    private List<Bitmap> imagini = new ArrayList<>();
    private List<ImaginiDomeniu> lista = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_imagini_magazine);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        List<String> linkuriImagini = new ArrayList<>();
        linkuriImagini.add("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS62pIqrwOMpFWi5ge6tsDrLFM1ig2pvD5RBLdVtuztug&s=10");
        linkuriImagini.add("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRBLB5pf_K5kGXW_h_P7z5VChbxaFE7hWj-2SWzi8xfD5hYFiQ8zzPjilHW&s=10");
        linkuriImagini.add("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR-GmuuhE0E8Mgh0NVsW50dzkDcB3wOgJkc2jj6agrEhg&s=10");
        linkuriImagini.add("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQassTMj7Xhba1n0pWNgr_b-bHOfGJ4lKTYSbYWb3hhkCIGw_wHadRm_Afn&s=10");
        linkuriImagini.add("https://pixnio.com/free-images/2024/03/23/2024-03-23-09-10-43-576x742.jpg");

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.myLooper());

        executor.execute(new Runnable() {
            @Override
            public void run() {
                for (String link : linkuriImagini) {
                    HttpURLConnection con = null;
                    try {
                        URL url = new URL(link);
                        con = (HttpURLConnection) url.openConnection();
                        con.setConnectTimeout(5000);
                        con.setReadTimeout(5000);
                        InputStream is = con.getInputStream();
                        imagini.add(BitmapFactory.decodeStream(is));
                    } catch (Exception e) {
                        e.printStackTrace();
                        imagini.add(null);
                    } finally {
                        if (con != null) con.disconnect();
                    }
                }

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        lista = new ArrayList<>();
                        lista.add(new ImaginiDomeniu("Carrefour", imagini.get(0), "https://www.carrefour.ro"));
                        lista.add(new ImaginiDomeniu("Cărturești", imagini.get(1), "https://carturesti.ro"));
                        lista.add(new ImaginiDomeniu("Lidl", imagini.get(2), "https://www.lidl.ro"));
                        lista.add(new ImaginiDomeniu("Non Stop", imagini.get(3), "https://ro.wikipedia.org/wiki/Magazin"));
                        lista.add(new ImaginiDomeniu("Librărie", imagini.get(4), "https://ro.wikipedia.org/wiki/Librărie"));

                        ListView lv = findViewById(R.id.imagini);
                        ImagineAdapter adapter = new ImagineAdapter(getApplicationContext(), R.layout.rand_imagine, lista);
                        lv.setAdapter(adapter);
                    }
                });
            }
        });

        ListView lv = findViewById(R.id.imagini);
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Intent it = new Intent(getApplicationContext(), WebViewActivity.class);
                it.putExtra("link", lista.get(i).getLink());
                startActivity(it);
            }
        });
    }

    public void inapoi(View view) {
        finish();
    }
}