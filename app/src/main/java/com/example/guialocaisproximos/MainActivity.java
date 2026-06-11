package com.example.guialocaisproximos;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.net.URLEncoder;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_CODE = 100;

    private Button btnLocalizacao;
    private Button btnBuscar;
    private Button btnLocaisSalvos;

    private TextView txtLatitude;
    private TextView txtLongitude;

    private Spinner spCategoria;

    private ListView listViewLocais;

    private ArrayList<String> listaLocais;
    private ArrayAdapter<String> adapterLocais;

    private ArrayList<Lugar> lugaresEncontrados;

    private double latitudeAtual;
    private double longitudeAtual;

    private RequestQueue requestQueue;

    private String[] categorias = {
            "Farmácia",
            "Hospital",
            "Restaurante",
            "Escola",
            "Praça"
    };

    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnLocalizacao = findViewById(R.id.btnLocalizacao);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnLocaisSalvos = findViewById(R.id.btnLocaisSalvos);

        txtLatitude = findViewById(R.id.txtLatitude);
        txtLongitude = findViewById(R.id.txtLongitude);

        spCategoria = findViewById(R.id.spCategoria);

        listViewLocais = findViewById(R.id.listViewLocais);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categorias
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategoria.setAdapter(adapter);

        listaLocais = new ArrayList<>();

        lugaresEncontrados = new ArrayList<>();

        adapterLocais = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listaLocais
        );

        listViewLocais.setAdapter(adapterLocais);

        listViewLocais.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Lugar lugarSelecionado =
                            lugaresEncontrados.get(position);

                    Intent intent =
                            new Intent(
                                    MainActivity.this,
                                    SalvarLocalActivity.class
                            );

                    intent.putExtra(
                            "nome",
                            lugarSelecionado.getNome()
                    );

                    intent.putExtra(
                            "categoria",
                            lugarSelecionado.getCategoria()
                    );

                    intent.putExtra(
                            "latitude",
                            lugarSelecionado.getLatitude()
                    );

                    intent.putExtra(
                            "longitude",
                            lugarSelecionado.getLongitude()
                    );

                    startActivity(intent);
                }
        );

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);
        verificarPermissao();

        requestQueue = Volley.newRequestQueue(this);

        btnLocalizacao.setOnClickListener(v -> verificarPermissao());

        btnBuscar.setOnClickListener(v -> {

            if (latitudeAtual == 0 || longitudeAtual == 0) {

                Toast.makeText(
                        this,
                        "Obtenha a localização primeiro",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            buscarLocaisTeste();

        });

        btnLocaisSalvos.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            LocaisSalvosActivity.class
                    );

            startActivity(intent);

        });
    }

    private void verificarPermissao() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            obterLocalizacao();

        } else {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE
            );
        }
    }

    private void obterLocalizacao() {

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        latitudeAtual = location.getLatitude();
                        longitudeAtual = location.getLongitude();

                        txtLatitude.setText(
                                "Latitude: " + latitudeAtual);

                        txtLongitude.setText(
                                "Longitude: " + longitudeAtual);

                    } else {

                        Toast.makeText(
                                this,
                                "Localização não encontrada",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == LOCATION_PERMISSION_CODE) {

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                obterLocalizacao();

            } else {

                Toast.makeText(
                        this,
                        "Permissão negada",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
    private void buscarLocaisTeste() {

        listaLocais.clear();
        lugaresEncontrados.clear();

        String tipo = "";

        switch (spCategoria.getSelectedItem().toString()) {

            case "Farmácia":
                tipo = "pharmacy";
                break;

            case "Hospital":
                tipo = "hospital";
                break;

            case "Restaurante":
                tipo = "restaurant";
                break;

            case "Escola":
                tipo = "school";
                break;

            case "Praça":
                tipo = "park";
                break;
        }

        String query =
                "[out:json];" +
                        "node[amenity=" + tipo + "]" +
                        "(around:5000," +
                        latitudeAtual + "," +
                        longitudeAtual + ");" +
                        "out;";

        try {

            String url =
                    "https://overpass-api.de/api/interpreter?data="
                            + URLEncoder.encode(
                            query,
                            "UTF-8"
                    );

            StringRequest request =
                    new StringRequest(
                            Request.Method.GET,
                            url,

                            response -> {

                                try {

                                    JSONObject json =
                                            new JSONObject(response);

                                    JSONArray elements =
                                            json.getJSONArray(
                                                    "elements"
                                            );

                                    for (int i = 0;
                                         i < elements.length();
                                         i++) {

                                        JSONObject obj =
                                                elements.getJSONObject(i);

                                        JSONObject tags =
                                                obj.optJSONObject(
                                                        "tags"
                                                );

                                        if (tags != null) {

                                            String nome =
                                                    tags.optString(
                                                            "name",
                                                            "Sem nome"
                                                    );

                                            Lugar lugar = new Lugar(
                                                    nome,
                                                    spCategoria.getSelectedItem().toString(),
                                                    obj.optDouble("lat"),
                                                    obj.optDouble("lon")
                                            );

                                            lugaresEncontrados.add(lugar);

                                            listaLocais.add(nome);
                                        }
                                    }

                                    adapterLocais.notifyDataSetChanged();

                                } catch (Exception e) {

                                    Toast.makeText(
                                            this,
                                            e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            },

                            error -> Toast.makeText(
                                    this,
                                    "Erro na Overpass",
                                    Toast.LENGTH_LONG
                            ).show()
                    );

            requestQueue.add(request);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}