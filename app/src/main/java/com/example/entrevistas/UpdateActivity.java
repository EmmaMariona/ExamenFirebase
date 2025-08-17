package com.example.entrevistas;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class UpdateActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion;
    private ImageView imgPreview;
    private Button btnActualizar;

    private String id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        imgPreview = findViewById(R.id.imgPreview);
        btnActualizar = findViewById(R.id.btnActualizar);

        id = getIntent().getStringExtra("id");

        btnActualizar.setOnClickListener(v -> actualizarEntrevista());
    }

    private void actualizarEntrevista() {
        String titulo = etTitulo.getText().toString();
        String descripcion = etDescripcion.getText().toString();

        Bitmap bitmap = null;
        if (imgPreview.getDrawable() instanceof BitmapDrawable) {
            bitmap = ((BitmapDrawable) imgPreview.getDrawable()).getBitmap();
        }

        String imagenBase64 = null;
        if (bitmap != null) {
            imagenBase64 = bitmapToBase64(bitmap);
        }

        DatabaseReference database = FirebaseDatabase.getInstance().getReference("entrevistas").child(id);

        Map<String, Object> datos = new HashMap<>();
        datos.put("titulo", titulo);
        datos.put("descripcion", descripcion);
        if (imagenBase64 != null) datos.put("imagen", imagenBase64);

        database.updateChildren(datos).addOnCompleteListener(task -> {
            if (task.isSuccessful()) Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private String bitmapToBase64(Bitmap bitmap) {
        android.util.Base64.encodeToString(bitmapToByteArray(bitmap), android.util.Base64.DEFAULT);
        return android.util.Base64.encodeToString(bitmapToByteArray(bitmap), android.util.Base64.DEFAULT);
    }

    private byte[] bitmapToByteArray(Bitmap bitmap) {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        return baos.toByteArray();
    }
}
