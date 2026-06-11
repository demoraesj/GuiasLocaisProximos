package com.example.guialocaisproximos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class LocaisSalvosActivity extends AppCompatActivity {

    private ListView listViewSalvos;

    private ArrayList<String> listaLocais;

    private ArrayAdapter<String> adapter;

    private ArrayList<String> idsDocumentos;

    private ArrayList<Lugar> lugares;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locais_salvos);

        listViewSalvos =
                findViewById(R.id.listViewSalvos);

        listaLocais = new ArrayList<>();

        lugares = new ArrayList<>();

        idsDocumentos = new ArrayList<>();

        adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        listaLocais
                );

        listViewSalvos.setAdapter(adapter);

        listViewSalvos.setOnItemClickListener(
                (parent, view, position, id) -> {

                    Lugar lugar = lugares.get(position);

                    Intent intent =
                            new Intent(
                                    LocaisSalvosActivity.this,
                                    SalvarLocalActivity.class
                            );

                    intent.putExtra(
                            "modoEdicao",
                            true
                    );

                    intent.putExtra(
                            "idDocumento",
                            idsDocumentos.get(position)
                    );

                    intent.putExtra(
                            "nome",
                            lugar.getNome()
                    );

                    intent.putExtra(
                            "categoria",
                            lugar.getCategoria()
                    );

                    intent.putExtra(
                            "observacao",
                            lugar.getObservacao()
                    );

                    intent.putExtra(
                            "finalidade",
                            lugar.getFinalidade()
                    );

                    intent.putExtra(
                            "latitude",
                            lugar.getLatitude()
                    );

                    intent.putExtra(
                            "longitude",
                            lugar.getLongitude()
                    );

                    startActivity(intent);
                }
        );

        db = FirebaseFirestore.getInstance();

        carregarLocais();

        listViewSalvos.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    confirmarExclusao(position);

                    return true;
                }
        );
    }

    private void carregarLocais() {

        listaLocais.clear();

        idsDocumentos.clear();

        db.collection("locais")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    for (var doc :
                            queryDocumentSnapshots.getDocuments()) {

                        Lugar lugar =
                                doc.toObject(Lugar.class);

                        if (lugar != null) {

                            lugares.add(lugar);

                            String texto =
                                    lugar.getNome()
                                            + " - "
                                            + lugar.getCategoria();

                            listaLocais.add(texto);

                            idsDocumentos.add(doc.getId());
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    private void confirmarExclusao(int position) {

        new AlertDialog.Builder(this)
                .setTitle("Excluir")
                .setMessage("Deseja excluir este local?")
                .setPositiveButton(
                        "Sim",
                        (dialog, which) -> excluirLocal(position)
                )
                .setNegativeButton(
                        "Não",
                        null
                )
                .show();
    }

    private void excluirLocal(int position) {

        String idDocumento =
                idsDocumentos.get(position);

        db.collection("locais")
                .document(idDocumento)
                .delete()
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Local excluído",
                            Toast.LENGTH_LONG
                    ).show();

                    carregarLocais();
                });
    }
}