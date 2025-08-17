package com.example.entrevistas;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_GALERIA = 100;
    private static final int REQ_CAMARA = 101;
    private static final int REQ_TOMAR_IMAGEN = 102;

    private EditText etTitulo, etDescripcion;
    private Button btnGaleria, btnCamara, btnTomarImagen, btnGrabar, btnReproducir, btnGuardar, btnVerLista;
    private ImageView imgPreview;

    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private String audioPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        btnGaleria = findViewById(R.id.btnGaleria);
        btnCamara = findViewById(R.id.btnCamara);
        btnTomarImagen = findViewById(R.id.btnTomarImagen);
        btnGrabar = findViewById(R.id.btnGrabar);
        btnReproducir = findViewById(R.id.btnReproducir);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVerLista = findViewById(R.id.btnVerLista);
        imgPreview = findViewById(R.id.imgPreview);

        btnGaleria.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, REQ_GALERIA);
        });

        btnCamara.setOnClickListener(v -> {
            if (checkPermission(Manifest.permission.CAMERA, 200)) {
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(intent, REQ_CAMARA);
            }
        });

        btnTomarImagen.setOnClickListener(v -> {
            if (checkPermission(Manifest.permission.CAMERA, 201)) {
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(intent, REQ_TOMAR_IMAGEN);
            }
        });

        btnGrabar.setOnClickListener(v -> {
            if (mediaRecorder == null) {
                if (checkPermission(Manifest.permission.RECORD_AUDIO, 300)) {
                    startRecording();
                }
            } else {
                stopRecording();
            }
        });

        btnReproducir.setOnClickListener(v -> {
            if (audioPath != null) playAudioLocal();
            else Toast.makeText(this, "No hay audio grabado", Toast.LENGTH_SHORT).show();
        });

        btnGuardar.setOnClickListener(v -> guardarEntrevista());
        btnVerLista.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListActivity.class);
            startActivity(intent);
        });
    }

    private boolean checkPermission(String permiso, int requestCode) {
        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(this, new String[]{permiso}, requestCode);
            return false;
        }
        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQ_GALERIA) {
                Uri imgUri = data.getData();
                imgPreview.setImageURI(imgUri);
            } else if (requestCode == REQ_CAMARA || requestCode == REQ_TOMAR_IMAGEN) {
                Bitmap foto = (Bitmap) data.getExtras().get("data");
                imgPreview.setImageBitmap(foto);
            }
        }
    }

    private void startRecording() {
        audioPath = getExternalFilesDir(null).getAbsolutePath() + "/grabacion.3gp";
        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setOutputFile(audioPath);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            btnGrabar.setText("Detener grabación");
            Toast.makeText(this, "Grabando...", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void stopRecording() {
        mediaRecorder.stop();
        mediaRecorder.release();
        mediaRecorder = null;
        btnGrabar.setText("Grabar audio");
        Toast.makeText(this, "Audio guardado", Toast.LENGTH_SHORT).show();
    }

    private void playAudioLocal() {
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(audioPath);
            mediaPlayer.prepare();
            mediaPlayer.start();
            Toast.makeText(this, "Reproduciendo...", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void playAudioBase64(String base64Audio) {
        try {
            byte[] audioBytes = android.util.Base64.decode(base64Audio, android.util.Base64.DEFAULT);
            File tempFile = File.createTempFile("tempAudio", ".3gp", getCacheDir());
            FileOutputStream fos = new FileOutputStream(tempFile);
            fos.write(audioBytes);
            fos.close();

            MediaPlayer mp = new MediaPlayer();
            mp.setDataSource(tempFile.getAbsolutePath());
            mp.prepare();
            mp.start();
            Toast.makeText(this, "Reproduciendo...", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al reproducir audio", Toast.LENGTH_SHORT).show();
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] bytes = baos.toByteArray();
        return android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT);
    }

    private void guardarEntrevista() {
        String titulo = etTitulo.getText().toString();
        String descripcion = etDescripcion.getText().toString();

        if (titulo.isEmpty()) {
            Toast.makeText(this, "El título es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap bitmap = null;
        if (imgPreview.getDrawable() != null) {
            if (imgPreview.getDrawable() instanceof BitmapDrawable) {
                bitmap = ((BitmapDrawable) imgPreview.getDrawable()).getBitmap();
            }
        }

        if (bitmap == null) {
            Toast.makeText(this, "No hay imagen seleccionada", Toast.LENGTH_SHORT).show();
            return;
        }

        String imagenBase64 = bitmapToBase64(bitmap);
        String audioBase64 = null;
        if (audioPath != null) {
            try {
                File file = new File(audioPath);
                byte[] bytes = new byte[(int) file.length()];
                FileInputStream fis = new FileInputStream(file);
                fis.read(bytes);
                fis.close();
                audioBase64 = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        Map<String, Object> datos = new HashMap<>();
        datos.put("titulo", titulo);
        datos.put("descripcion", descripcion);
        datos.put("imagen", imagenBase64);
        datos.put("audio", audioBase64 != null ? audioBase64 : "");

        DatabaseReference database = FirebaseDatabase.getInstance().getReference("entrevistas");
        database.push().setValue(datos).addOnCompleteListener(task -> {
            if (task.isSuccessful()) Toast.makeText(this, "Guardado en Realtime Database", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
