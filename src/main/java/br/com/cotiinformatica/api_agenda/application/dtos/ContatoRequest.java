package br.com.cotiinformatica.api_agenda.application.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContatoRequest(

        @NotBlank(message = "Informe o nome do contato.")
        @Size(min = 6, max = 150, message = "O nome de conter de 6 a 150 caracteres.")
        String nome,

        @NotBlank(message = "Informe o email do contato.")
        @Email(message = "Informe um endereço de email válido.")
        String email
) {
}
