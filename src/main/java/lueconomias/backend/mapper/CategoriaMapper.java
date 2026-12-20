package lueconomias.backend.mapper;

import lueconomias.backend.dto.request.CategoriaRequest;
import lueconomias.backend.dto.resposta.CategoriaResposta;
import lueconomias.backend.model.CategoriaModel;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public void preencherCategoria(
            CategoriaModel categoria,
            CategoriaRequest request
    ) {

        categoria.setNome(request.nome().trim());
        categoria.setTipo(request.tipo());

        categoria.setIgnorarLimite(
                Boolean.TRUE.equals(request.ignorarLimite())
        );
    }

    public CategoriaResposta resposta(
            CategoriaModel categoria
    ) {

        return new CategoriaResposta(
                categoria.getId(),
                categoria.getNome(),
                categoria.getTipo(),
                categoria.getOrdem(),
                categoria.isIgnorarLimite()
        );
    }
}