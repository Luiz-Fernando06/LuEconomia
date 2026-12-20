package lueconomias.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import lueconomias.backend.dto.request.*;
import lueconomias.backend.dto.resposta.*;
import lueconomias.backend.enums.TipoDeCategoria;
import lueconomias.backend.service.CategoriaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService service;

    @PostMapping
    public ResponseEntity<CategoriaResposta> criar(
            @RequestBody @Valid CategoriaRequest request
    ) {

        CategoriaResposta response = service.criar(request);

        URI location = URI.create(
                "/v1/categorias/" + response.id()
        );

        return ResponseEntity
                .created(location)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResposta>> listar(
            @RequestParam(required = false) TipoDeCategoria tipo
    ) {

        return ResponseEntity.ok(service.listar(tipo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResposta> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid CategoriaRequest request
    ) {

        return ResponseEntity.ok(
                service.atualizar(id, request)
        );
    }

    @PatchMapping("/ordenacao")
    public ResponseEntity<List<CategoriaResposta>> alterarOrdenacao(
            @RequestBody @Valid CategoriaOrdenacaoRequest request
    ) {

        return ResponseEntity.ok(
                service.alterarOrdenacao(request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id
    ) {

        service.excluir(id);

        return ResponseEntity.noContent().build();
    }
}