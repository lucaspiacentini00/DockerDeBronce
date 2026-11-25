package modelo;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Entidad de la tabla `combate`: historial de peleas. */
@Entity
@Table(name = "combate")
public class Combate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_ganador", nullable = false)
    private Caballero ganador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_perdedor", nullable = false)
    private Caballero perdedor;

    // Puede ser null (ON DELETE SET NULL en la BD)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_escenario")
    private Escenario escenario;

    // La rellena MySQL con DEFAULT CURRENT_TIMESTAMP: JPA solo la lee
    @Column(name = "fecha_combate", insertable = false, updatable = false)
    private LocalDateTime fechaCombate;

    public Combate() {
    }

    public Combate(Caballero ganador, Caballero perdedor, Escenario escenario) {
        this.ganador = ganador;
        this.perdedor = perdedor;
        this.escenario = escenario;
    }

    public int getId() { return id; }
    public Caballero getGanador() { return ganador; }
    public Caballero getPerdedor() { return perdedor; }
    public Escenario getEscenario() { return escenario; }
    public LocalDateTime getFechaCombate() { return fechaCombate; }
}
