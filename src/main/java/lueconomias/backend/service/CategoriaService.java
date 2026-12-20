package lueconomias.backend.service;

import lombok.RequiredArgsConstructor;
import lueconomias.backend.dto.request.CategoriaOrdenacaoRequest;
import lueconomias.backend.dto.request.CategoriaRequest;
import lueconomias.backend.dto.resposta.CategoriaResposta;
import lueconomias.backend.enums.TipoDeCategoria;
import lueconomias.backend.excecao.ApiException;
import lueconomias.backend.model.CategoriaModel;
import lueconomias.backend.repository.CategoriaRepository;
import lueconomias.backend.mapper.CategoriaMapper;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository repository;
    private final CategoriaMapper mapper;

    // Criar categoria

    @Transactional
    public CategoriaResposta criar(CategoriaRequest request) {

        CategoriaModel categoria = new CategoriaModel();

        mapper.preencherCategoria(categoria, request);

        categoria.setOrdem(proximaOrdem(request.tipo()));

        return mapper.resposta(repository.save(categoria));
    }

    // Listar categorias

    public List<CategoriaResposta> listar(TipoDeCategoria tipo) {

        Sort ordenacao = Sort.by("tipo", "ordem", "id");

        List<CategoriaModel> categorias;

        if (tipo == null) {
            categorias = repository.findAll(ordenacao);
        } else {
            categorias = repository.findByTipo(tipo, ordenacao);
        }

        return categorias.stream()
                .map(mapper::resposta)
                .toList();
    }

    // Atualizar categoria

    @Transactional
    public CategoriaResposta atualizar(
            Long id,
            CategoriaRequest request
    ) {

        CategoriaModel categoria = buscarEntidade(id);

        if (categoria.getTipo() != request.tipo()) {

            // TODO: Validar vínculos com Alocacao,
            // Divida e Reserva antes de alterar o tipo.

            categoria.setOrdem(proximaOrdem(request.tipo()));
        }

        mapper.preencherCategoria(categoria, request);

        return mapper.resposta(categoria);
    }

    // Excluir categoria

    @Transactional
    public void excluir(Long id) {

        CategoriaModel categoria = buscarEntidade(id);

        try {

            repository.delete(categoria);
            repository.flush();

        } catch (DataIntegrityViolationException ex) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "CATEGORIA_EM_USO",
                    "Não é possível excluir uma categoria em uso"
            );
        }
    }

    // Alterar ordenação das categorias

    @Transactional
    public List<CategoriaResposta> alterarOrdenacao(
            CategoriaOrdenacaoRequest request
    ) {

        List<Long> ids = request.ids();

        // Verificar IDs duplicados

        if (new HashSet<>(ids).size() != ids.size()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "DADOS_INVALIDOS",
                    "Existem categorias duplicadas na requisição"
            );
        }

        List<CategoriaModel> categorias =
                repository.findAllById(ids);

        // Verificar se todas as categorias existem

        if (categorias.size() != ids.size()) {

            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "RECURSO_NAO_ENCONTRADO",
                    "Uma ou mais categorias não foram encontradas"
            );
        }

        TipoDeCategoria tipo = categorias.get(0).getTipo();

        // Verificar se pertencem ao mesmo tipo

        if (categorias.stream()
                .anyMatch(c -> c.getTipo() != tipo)) {

            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "CATEGORIA_INCOMPATIVEL",
                    "As categorias devem pertencer ao mesmo tipo"
            );
        }

        // Verificar se todas as categorias do tipo foram enviadas

        if (repository.countByTipo(tipo) != ids.size()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "DADOS_INVALIDOS",
                    "Informe todas as categorias desse tipo"
            );
        }

        // Mapear categorias pelo ID

        Map<Long, CategoriaModel> mapa = categorias.stream()
                .collect(Collectors.toMap(
                        CategoriaModel::getId,
                        categoria -> categoria
                ));

        List<CategoriaResposta> respostas = new ArrayList<>();

        // Atualizar posições automaticamente

        for (int i = 0; i < ids.size(); i++) {

            CategoriaModel categoria = mapa.get(ids.get(i));

            categoria.setOrdem(i + 1);

            respostas.add(mapper.resposta(categoria));
        }

        return respostas;
    }

    // Métodos auxiliares para consultar o banco

    // Determinar a próxima posição disponível

    private int proximaOrdem(TipoDeCategoria tipo) {

        Optional<CategoriaModel> resultado =
                repository.findTopByTipoOrderByOrdemDesc(tipo);

        if (resultado.isPresent()) {

            CategoriaModel categoria = resultado.get();

            return categoria.getOrdem() + 1;
        }

        return 1;
    }

    // Buscar entidade pelo ID

    private CategoriaModel buscarEntidade(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "RECURSO_NAO_ENCONTRADO",
                        "Categoria não encontrada"
                ));
    }

}