package lueconomias.backend.excecao;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String erro;

    public ApiException(
            HttpStatus status,
            String erro,
            String mensagem
    ) {
        super(mensagem);

        this.status = status;
        this.erro = erro;
    }
}