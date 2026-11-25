package modelo;

import jakarta.persistence.*;

/**
 * Entidad de la tabla `armadura`.
 * Relación ONE TO ONE con Caballero: cada caballero tiene como máximo una armadura
 * y cada armadura pertenece a un único caballero.
 * Armadura es el lado "propietario": la tabla armadura guarda la clave foránea id_caballero (UNIQUE).
 */
@Entity
@Table(name = "armadura")
public class Armadura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nombre", length = 50)
    private String nombre;

    @Column(name = "material", length = 30)
    private String material;

    @Column(name = "defensa")
    private int defensa;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_caballero", nullable = false, unique = true)
    private Caballero caballero;

    // JPA exige un constructor vacío
    public Armadura() {
    }

    public Armadura(String nombre, String material, int defensa) {
        this.nombre = nombre;
        this.material = material;
        this.defensa = defensa;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public int getDefensa() { return defensa; }
    public void setDefensa(int defensa) { this.defensa = defensa; }
    public Caballero getCaballero() { return caballero; }
    public void setCaballero(Caballero caballero) { this.caballero = caballero; }

    @Override
    public String toString() {
        return "Armadura{id=" + id + ", nombre='" + nombre + "', material='" + material + "', defensa=" + defensa + '}';
    }
}
