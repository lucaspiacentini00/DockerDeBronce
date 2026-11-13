package modelo;

public class Escenario {
    private int id;
    private String nombre;
    private String archivoImagen;

    public Escenario(int id, String nombre, String archivoImagen) {
        this.id = id;
        this.nombre = nombre;
        this.archivoImagen = archivoImagen;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getArchivoImagen() { return archivoImagen; }
}