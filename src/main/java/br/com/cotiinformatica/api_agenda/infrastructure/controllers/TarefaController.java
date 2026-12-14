package br.com.cotiinformatica.api_agenda.infrastructure.controllers;

import br.com.cotiinformatica.api_agenda.application.dtos.TarefaRequest;
import br.com.cotiinformatica.api_agenda.application.dtos.TarefaResponse;
import br.com.cotiinformatica.api_agenda.application.services.TarefaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tarefa")
public class TarefaController {

    @Autowired
    private TarefaService tarefaService;

    @PostMapping
    public ResponseEntity<TarefaResponse> post(@Valid @RequestBody TarefaRequest request) {
        return ResponseEntity.status(201).body(tarefaService.criar(request));
    }

    @GetMapping
    public ResponseEntity<Page<TarefaResponse>> getAll(
            @RequestParam(name = "pagina", defaultValue = "0") int pagina,
            @RequestParam(name = "tamanho", defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok(tarefaService.consultar(pagina, tamanho));
    }

    @GetMapping("{id}")
    public ResponseEntity<TarefaResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(tarefaService.obterPorId(id));
    }

    @PutMapping("{id}")
    public ResponseEntity<TarefaResponse> put(
            @PathVariable Integer id,
            @Valid @RequestBody TarefaRequest request
    ) {
        return ResponseEntity.ok(tarefaService.alterar(id, request));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<TarefaResponse> delete(@PathVariable Integer id) {
        return ResponseEntity.ok(tarefaService.excluir(id));
    }
}
