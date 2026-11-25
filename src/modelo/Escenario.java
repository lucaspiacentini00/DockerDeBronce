package modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "escenarios")
public class Escenario {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "nombre", length = 50)
    private String nombre;

    @Column(name = "archivo_imagen", length = 50)
    private String archivoImagen;

    // JPA exige un constructor vacío
    public Escenario() {
    }

    public Escenario(int id, String nombre, String archivoImagen) {
        this.id = id;
        this.nombre = nombre;
        this.archivoImagen = archivoImagen;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getArchivoImagen() { return archivoImagen; }
}
