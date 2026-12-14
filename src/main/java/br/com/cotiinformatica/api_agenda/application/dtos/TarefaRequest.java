package br.com.cotiinformatica.api_agenda.application.dtos;

import br.com.cotiinformatica.api_agenda.domain.enums.Categoria;
import br.com.cotiinformatica.api_agenda.domain.enums.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record TarefaRequest(

        @NotBlank(message = "Informe o nome da tarefa.")
        @Size(max = 100, message = "O nome da tarefa deve conter até 100 caracteres.")
        String nome,

        @NotNull(message = "Informe a data da tarefa.")
        LocalDate data,

        @NotNull(message = "Informe a hora da tarefa.")
        LocalTime hora,

        @NotNull(message = "Informe a categoria da tarefa.")
        Categoria categoria,

        @NotNull(message = "Informe a prioridade da tarefa.")
        Prioridade prioridade,

        @NotNull(message = "Informe se a tarefa foi finalizada.")
        Boolean finalizado
) {
}
