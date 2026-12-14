package br.com.cotiinformatica.api_agenda.application.dtos;

import br.com.cotiinformatica.api_agenda.domain.enums.Categoria;
import br.com.cotiinformatica.api_agenda.domain.enums.Prioridade;

import java.time.LocalDate;
import java.time.LocalTime;

public record TarefaResponse(
        Integer id,
        String nome,
        LocalDate data,
        LocalTime hora,
        Categoria categoria,
        Prioridade prioridade,
        Boolean finalizado
) {
}
