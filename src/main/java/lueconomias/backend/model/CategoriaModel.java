package lueconomias.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lueconomias.backend.enums.TipoDeCategoria;

@Entity
@Getter
@Setter
@Table(name="categoria")
public class CategoriaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDeCategoria tipo;

    @Column(nullable = false)
    private int ordem;

    @Column(nullable = false)
    private boolean ignorarLimite;

}




