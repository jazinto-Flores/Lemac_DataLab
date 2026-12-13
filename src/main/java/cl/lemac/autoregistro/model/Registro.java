package cl.lemac.autoregistro.model;

import jakarta.persistence.*;

@Entity
@Table(name = "registros")
public class Registro {
    @Id
    @Column(length = 180)
    public String id;

    @Column(nullable = false)
    public String fechaDia;

    @Column(nullable = false)
    public String ambito;

    @Column(nullable = false)
    public int nivel;

    public Integer nivelElevacion;
    public Integer horasSueno;
    public boolean riesgoAlto;
    public boolean psicosis;

    @Column(nullable = false)
    public String opcion = "";

    @Column(nullable = false)
    public String accion = "";

    public String estadoObjetivo;

    @Column(length = 1000)
    public String notas = "";

    @Column(nullable = false)
    public long modificadoUtc;

    @Column(nullable = false)
    public boolean eliminado = false;

    @Column(nullable = false)
    public boolean editado = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    public Usuario usuario;
}
