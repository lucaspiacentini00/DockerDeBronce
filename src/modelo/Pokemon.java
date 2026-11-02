package modelo;

public class Pokemon {
    private int id;
    private String nombre;
    private String tipo;
    private int fuerza;
    private int hp;
    private int hpMax;
    private int ataque;
    private String habilidades;

    // Constructor completo para cuando recuperas los datos desde la BD
    public Pokemon(int id, String nombre, String tipo, int fuerza, int hp, int ataque, String habilidades) {
        this.id = id;
        this.nombre = nombre;
        this.tipo = tipo;
        this.fuerza = fuerza;
        this.hp = hp;
        this.hpMax = hp; // El HP inicial sirve como límite máximo
        this.ataque = ataque;
        this.habilidades = habilidades;
    }

    // Métodos para controlar el estado en combate
    public void recibirDano(int cantidad) {
        this.hp -= cantidad;
        if (this.hp < 0) {
            this.hp = 0;
        }
    }

    public boolean estaDebilitado() {
        return this.hp <= 0;
    }

    // Getters y Setters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public int getFuerza() { return fuerza; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public int getHpMax() { return hpMax; }
    public int getAtaque() { return ataque; }
    public String getHabilidades() { return habilidades; }
}