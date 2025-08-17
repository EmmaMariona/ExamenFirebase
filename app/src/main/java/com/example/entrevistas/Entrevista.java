package com.example.entrevistas;

public class Entrevista {
    private String id;
    private String titulo;
    private String descripcion;
    private String imagen;
    private String audio;

    public Entrevista() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public String getAudio() { return audio; }
    public void setAudio(String audio) { this.audio = audio; }
}
