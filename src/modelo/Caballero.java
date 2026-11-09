package modelo; // Ajusta el paquete según la estructura de tu proyecto

public class Caballero {

    private int id;
    private String nombre;
    private String constelacion;
    private String rango;
    private int hp;
    private int ptsAtaque;
    private String nombreAtaque;
    private String tecnicaEspecial;
    private int ptsEspecial;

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

    //Uno vacío por si hace falta luego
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
                '}';
    }
}