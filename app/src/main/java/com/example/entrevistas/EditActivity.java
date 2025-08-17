package com.example.entrevistas;


import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EditActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion;
    private Button btnActualizar, btnEliminar;
    private String id;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        etTitulo = findViewById(R.id.etTituloEdit);
        etDescripcion = findViewById(R.id.etDescripcionEdit);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);

        id = getIntent().getStringExtra("id");

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("entrevistas").child(id);

        btnActualizar.setOnClickListener(v -> {
            String titulo = etTitulo.getText().toString();
            String descripcion = etDescripcion.getText().toString();
            dbRef.child("titulo").setValue(titulo);
            dbRef.child("descripcion").setValue(descripcion);
            Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show();
        });

        btnEliminar.setOnClickListener(v -> {
            dbRef.removeValue();
            Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
