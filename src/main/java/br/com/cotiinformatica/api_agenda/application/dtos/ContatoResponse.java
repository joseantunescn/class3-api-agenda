package br.com.cotiinformatica.api_agenda.application.dtos;

public record ContatoResponse(
        Integer id,
        String nome,
        String email
) {
}
