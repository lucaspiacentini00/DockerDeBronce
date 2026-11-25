package modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "caballero")
public class Caballero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "nombre", length = 50)
    private String nombre;

    @Column(name = "constelacion", length = 50)
    private String constelacion;

    @Column(name = "rango", length = 30)
    private String rango;

    @Column(name = "hp")
    private int hp;

    @Column(name = "pts_ataque")
    private int ptsAtaque;

    @Column(name = "nombre_ataque", length = 100)
    private String nombreAtaque;

    @Column(name = "tecnica_especial", length = 100)
    private String tecnicaEspecial;

    @Column(name = "pts_especial")
    private int ptsEspecial;

    @Column(name = "victorias")
    private int victorias;

    @Column(name = "derrotas")
    private int derrotas;

    // Constructor:
    public Caballero(int id, String nombre, String constelacion, String rango, int hp, int ptsAtaque, String nombreAtaque, String tecnicaEspecial, int ptsEspecial) {
        this.id = id;
        this.nombre = nombre;
        this.constelacion = constelacion;
        this.rango = rango;
        this.hp = hp;
        this.ptsAtaque = ptsAtaque;
        this.nombreAtaque = nombreAtaque;
        this.tecnicaEspecial = tecnicaEspecial;
        this.ptsEspecial = ptsEspecial;
    }

    // JPA exige un constructor vacío
    public Caballero() {
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getConstelacion() {
        return constelacion;
    }

    public void setConstelacion(String constelacion) {
        this.constelacion = constelacion;
    }

    public String getRango() {
        return rango;
    }

    public void setRango(String rango) {
        this.rango = rango;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getPtsAtaque() {
        return ptsAtaque;
    }

    public void setPtsAtaque(int ptsAtaque) {
        this.ptsAtaque = ptsAtaque;
    }

    public String getNombreAtaque() {
        return nombreAtaque;
    }

    public void setNombreAtaque(String nombreAtaque) {
        this.nombreAtaque = nombreAtaque;
    }

    public String getTecnicaEspecial() {
        return tecnicaEspecial;
    }

    public void setTecnicaEspecial(String tecnicaEspecial) {
        this.tecnicaEspecial = tecnicaEspecial;
    }

    public int getPtsEspecial() {
        return ptsEspecial;
    }

    public void setPtsEspecial(int ptsEspecial) {
        this.ptsEspecial = ptsEspecial;
    }

    public int getVictorias() {
        return victorias;
    }

    public void setVictorias(int victorias) {
        this.victorias = victorias;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public void setDerrotas(int derrotas) {
        this.derrotas = derrotas;
    }

    // Métxdo toString útil para depurar o mostrar por consola
    @Override
    public String toString() {
        return "Caballero{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", constelacion='" + constelacion + '\'' +
                ", rango='" + rango + '\'' +
                ", hp=" + hp +
                ", ptsAtaque=" + ptsAtaque +
                ", nombreAtaque='" + nombreAtaque + '\'' +
                ", tecnicaEspecial='" + tecnicaEspecial + '\'' +
                ", ptsEspecial=" + ptsEspecial +
                ", victorias=" + victorias +
                ", derrotas=" + derrotas +
                '}';
    }
}