package com.example.guialocaisproximos;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class SalvarLocalActivity extends AppCompatActivity {

    private TextView txtNomeLocal;
    private TextView txtCategoriaLocal;

    private EditText edtObservacao;

    private Spinner spFinalidade;

    private Button btnSalvar;

    private FirebaseFirestore db;

    private double latitude;
    private double longitude;

    private boolean modoEdicao;

    private String idDocumento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salvar_local);

        txtNomeLocal =
                findViewById(R.id.txtNomeLocal);

        txtCategoriaLocal =
                findViewById(R.id.txtCategoriaLocal);

        edtObservacao =
                findViewById(R.id.edtObservacao);

        spFinalidade =
                findViewById(R.id.spFinalidade);

        btnSalvar =
                findViewById(R.id.btnSalvar);

        db = FirebaseFirestore.getInstance();

        String nome =
                getIntent().getStringExtra("nome");

        String categoria =
                getIntent().getStringExtra("categoria");

        latitude =
                getIntent().getDoubleExtra(
                        "latitude",
                        0
                );

        longitude =
                getIntent().getDoubleExtra(
                        "longitude",
                        0
                );

        modoEdicao =
                getIntent().getBooleanExtra(
                        "modoEdicao",
                        false
                );

        idDocumento =
                getIntent().getStringExtra(
                        "idDocumento"
                );

        txtNomeLocal.setText(nome);

        txtCategoriaLocal.setText(categoria);

        if (modoEdicao) {

            String observacao =
                    getIntent().getStringExtra(
                            "observacao"
                    );

            String finalidade =
                    getIntent().getStringExtra(
                            "finalidade"
                    );

            edtObservacao.setText(observacao);

            btnSalvar.setText("Atualizar Local");
        }

        String[] finalidades = {
                "Saúde",
                "Estudo",
                "Lazer",
                "Compras",
                "Outros"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        finalidades
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spFinalidade.setAdapter(adapter);

        btnSalvar.setOnClickListener(v -> {

            if (modoEdicao) {

                atualizarLocal();

            } else {

                salvarLocal();
            }
        });
    }

    private void salvarLocal() {

        Lugar lugar = new Lugar();

        lugar.setNome(
                txtNomeLocal.getText().toString()
        );

        lugar.setCategoria(
                txtCategoriaLocal.getText().toString()
        );

        lugar.setObservacao(
                edtObservacao.getText().toString()
        );

        lugar.setFinalidade(
                spFinalidade.getSelectedItem().toString()
        );

        lugar.setLatitude(latitude);

        lugar.setLongitude(longitude);

        db.collection("locais")
                .add(lugar)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            this,
                            "Local salvo com sucesso",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Erro ao salvar",
                            Toast.LENGTH_LONG
                    ).show();

                });
    }

    private void atualizarLocal() {

        db.collection("locais")
                .document(idDocumento)
                .update(
                        "observacao",
                        edtObservacao.getText().toString(),

                        "finalidade",
                        spFinalidade.getSelectedItem().toString()
                )
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Local atualizado",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();

                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Erro ao atualizar",
                            Toast.LENGTH_LONG
                    ).show();

                });
    }
}