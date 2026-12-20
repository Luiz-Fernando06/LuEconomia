package lueconomias.backend.excecao;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import lueconomias.backend.dto.resposta.ErroResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.ErrorResponse;

import java.time.OffsetDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErroResponse> tratarApiException(
            ApiException ex,
            HttpServletRequest request
    ) {
        return criarResposta(
                ex.getStatus(),
                ex.getErro(),
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        String mensagem = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getDefaultMessage())
                .findFirst()
                .orElse("Dados inválidos");

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                mensagem,
                request
        );
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErroResponse> tratarDadosInvalidos(
            Exception ex,
            HttpServletRequest request
    ) {
        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                "Dados ou formatos inválidos",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInterno(
            Exception ex,
            HttpServletRequest request
    ) {

        if (ex instanceof ErrorResponse erroSpring) {

            HttpStatusCode status = erroSpring.getStatusCode();

            if (status.is4xxClientError()) {
                return criarResposta(
                        status,
                        status.value() == 404
                                ? "RECURSO_NAO_ENCONTRADO"
                                : "DADOS_INVALIDOS",
                        "Não foi possível processar a requisição",
                        request
                );
            }
        }

        log.error("Erro interno da aplicação", ex);

        return criarResposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "ERRO_INTERNO",
                "Ocorreu um erro interno no servidor",
                request
        );
    }

    private ResponseEntity<ErroResponse> criarResposta(
            HttpStatusCode status,
            String erro,
            String mensagem,
            HttpServletRequest request
    ) {

        ErroResponse response = new ErroResponse(
                OffsetDateTime.now(),
                status.value(),
                erro,
                mensagem,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}