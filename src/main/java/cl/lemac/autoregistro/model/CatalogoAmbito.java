package cl.lemac.autoregistro.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "catalogo_ambitos")
public class CatalogoAmbito {
    @Id
    @Column(length = 50)
    public String ambito;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "catalogo_opciones", joinColumns = @JoinColumn(name = "ambito"))
    @Column(name = "opcion")
    @OrderColumn(name = "orden")
    public List<String> opciones = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "catalogo_acciones", joinColumns = @JoinColumn(name = "ambito"))
    @Column(name = "accion")
    @OrderColumn(name = "orden")
    public List<String> acciones = new ArrayList<>();
}
