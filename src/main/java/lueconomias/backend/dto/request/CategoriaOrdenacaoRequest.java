package lueconomias.backend.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record CategoriaOrdenacaoRequest(

        @NotEmpty(message = "Informe as categorias")
        List<
                @NotNull(message = "O ID é obrigatório")
                @Positive(message = "O ID deve ser positivo")
                        Long
                > ids

) {}