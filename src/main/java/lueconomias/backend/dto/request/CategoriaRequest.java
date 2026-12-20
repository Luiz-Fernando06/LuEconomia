package lueconomias.backend.dto.request;

import jakarta.validation.constraints.*;
import lueconomias.backend.enums.TipoDeCategoria;

public record CategoriaRequest(

        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotNull(message = "O tipo é obrigatório")
        TipoDeCategoria tipo,

        boolean ignorarLimite

) {}