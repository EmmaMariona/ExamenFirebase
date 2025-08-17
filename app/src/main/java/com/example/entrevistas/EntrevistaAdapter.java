package com.example.entrevistas;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class EntrevistaAdapter extends RecyclerView.Adapter<EntrevistaAdapter.ViewHolder> {

    private ArrayList<Entrevista> lista;
    private Context context;

    public EntrevistaAdapter(ArrayList<Entrevista> lista, Context context) {
        this.lista = lista;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Entrevista e = lista.get(position);
        holder.titulo.setText(e.getTitulo());
        holder.descripcion.setText(e.getDescripcion());

        if (e.getImagen() != null && !e.getImagen().isEmpty()) {
            byte[] bytes = Base64.decode(e.getImagen(), Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            holder.imagen.setImageBitmap(bitmap);
        }

        holder.play.setOnClickListener(v -> {
            if (e.getAudio() != null && !e.getAudio().isEmpty()) {
                ((MainActivity) context).playAudioBase64(e.getAudio());
            } else {
                Toast.makeText(context, "No hay audio", Toast.LENGTH_SHORT).show();
            }
        });

        holder.edit.setOnClickListener(v -> {
            Intent intent = new Intent(context, UpdateActivity.class);
            intent.putExtra("id", e.getId());
            context.startActivity(intent);
        });

        holder.delete.setOnClickListener(v -> {
            if (e.getId() != null) {
                FirebaseDatabase.getInstance().getReference("entrevistas")
                        .child(e.getId()).removeValue()
                        .addOnSuccessListener(aVoid -> Toast.makeText(context, "Eliminado", Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imagen;
        TextView titulo, descripcion;
        Button play, edit, delete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imagen = itemView.findViewById(R.id.itemImg);
            titulo = itemView.findViewById(R.id.itemTitulo);
            descripcion = itemView.findViewById(R.id.itemDesc);
            play = itemView.findViewById(R.id.itemPlay);
            edit = itemView.findViewById(R.id.itemEdit);
            delete = itemView.findViewById(R.id.itemDelete);
        }
    }
}
