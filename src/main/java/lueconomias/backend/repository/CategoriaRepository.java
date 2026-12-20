package lueconomias.backend.repository;

import lueconomias.backend.enums.TipoDeCategoria;
import lueconomias.backend.model.CategoriaModel;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository
        extends JpaRepository<CategoriaModel, Long> {

    List<CategoriaModel> findByTipo(
            TipoDeCategoria tipo,
            Sort sort
    );

    Optional<CategoriaModel> findTopByTipoOrderByOrdemDesc(
            TipoDeCategoria tipo
    );

    long countByTipo(TipoDeCategoria tipo);
}

