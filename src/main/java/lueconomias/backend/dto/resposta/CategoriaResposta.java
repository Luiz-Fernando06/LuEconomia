package lueconomias.backend.dto.resposta;

import lueconomias.backend.enums.TipoDeCategoria;

public record CategoriaResposta(
        Long id,
        String nome,
        TipoDeCategoria tipo,
        int ordem,
        boolean ignorarLimite

) {}