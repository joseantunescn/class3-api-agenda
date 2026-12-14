package br.com.cotiinformatica.api_agenda.application.services;

import br.com.cotiinformatica.api_agenda.application.dtos.TarefaRequest;
import br.com.cotiinformatica.api_agenda.application.dtos.TarefaResponse;
import br.com.cotiinformatica.api_agenda.domain.entities.Tarefa;
import br.com.cotiinformatica.api_agenda.infrastructure.repositories.TarefaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TarefaService {

    private static final int TAMANHO_MAXIMO_PAGINA = 20;

    @Autowired
    private TarefaRepository tarefaRepository;

    public TarefaResponse criar(TarefaRequest request) {
        var tarefa = new Tarefa();
        atualizarDados(tarefa, request);
        return toResponse(tarefaRepository.save(tarefa));
    }

    public Page<TarefaResponse> consultar(int pagina, int tamanho) {
        var tamanhoPagina = Math.min(tamanho, TAMANHO_MAXIMO_PAGINA);
        var paginacao = PageRequest.of(pagina, tamanhoPagina, Sort.by("nome").ascending());

        return tarefaRepository.findAll(paginacao)
                .map(this::toResponse);
    }

    public TarefaResponse obterPorId(Integer id) {
        return toResponse(buscarPorId(id));
    }

    public TarefaResponse alterar(Integer id, TarefaRequest request) {
        var tarefa = buscarPorId(id);
        atualizarDados(tarefa, request);
        return toResponse(tarefaRepository.save(tarefa));
    }

    public TarefaResponse excluir(Integer id) {
        var tarefa = buscarPorId(id);
        tarefaRepository.delete(tarefa);
        return toResponse(tarefa);
    }

    private Tarefa buscarPorId(Integer id) {
        return tarefaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tarefa não encontrada."
                ));
    }

    private void atualizarDados(Tarefa tarefa, TarefaRequest request) {
        tarefa.setNome(request.nome());
        tarefa.setData(request.data());
        tarefa.setHora(request.hora());
        tarefa.setCategoria(request.categoria());
        tarefa.setPrioridade(request.prioridade());
        tarefa.setFinalizado(request.finalizado());
    }

    private TarefaResponse toResponse(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getNome(),
                tarefa.getData(),
                tarefa.getHora(),
                tarefa.getCategoria(),
                tarefa.getPrioridade(),
                tarefa.getFinalizado()
        );
    }
}
