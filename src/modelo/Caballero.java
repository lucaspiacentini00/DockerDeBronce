package modelo;

public class Caballero {
    private int id;
    private String nombre;
    private String constelacion;
    private String rango;
    private int hp;
    private int ataque;
    private String tecnicaEspecial;

    // Constructor vacío
    public Caballero() {
    }

    // Constructor con todos los atributos
    public Caballero(int id, String nombre, String constelacion, String rango, int hp, int ataque, String tecnicaEspecial) {
        this.id = id;
        this.nombre = nombre;
        this.constelacion = constelacion;
        this.rango = rango;
        this.hp = hp;
        this.ataque = ataque;
        this.tecnicaEspecial = tecnicaEspecial;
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

    public int getAtaque() {
        return ataque;
    }

    public void setAtaque(int ataque) {
        this.ataque = ataque;
    }

    public String getTecnicaEspecial() {
        return tecnicaEspecial;
    }

    public void setTecnicaEspecial(String tecnicaEspecial) {
        this.tecnicaEspecial = tecnicaEspecial;
    }

    @Override
    public String toString() {
        return "Caballero{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", constelacion='" + constelacion + '\'' +
                ", rango='" + rango + '\'' +
                ", hp=" + hp +
                ", ataque=" + ataque +
                ", tecnicaEspecial='" + tecnicaEspecial + '\'' +
                '}';
    }
}