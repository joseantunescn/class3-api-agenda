package br.com.cotiinformatica.api_agenda.application.services;

import br.com.cotiinformatica.api_agenda.application.dtos.ContatoRequest;
import br.com.cotiinformatica.api_agenda.application.dtos.ContatoResponse;
import br.com.cotiinformatica.api_agenda.domain.entities.Contato;
import br.com.cotiinformatica.api_agenda.infrastructure.repositories.ContatoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.awt.print.Pageable;

@Service
public class ContatoService {

    @Autowired
    private ContatoRepository contatoRepository;

    public ContatoResponse criar(ContatoRequest request) {

        //Instanciando a classe de entidade
        var contato = new Contato();

        //Capturar os dados da requisição
        contato.setNome(request.nome());
        contato.setEmail(request.email());

        //Salvar no banco de dados
        contatoRepository.save(contato);

        //Retornar os dados da resposta
        return toResponse(contato);
    }

    public ContatoResponse alterar(Integer id, ContatoRequest request) {

        //Buscar o contato no banco de dados através do ID
        var contato = contatoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contato não encontrado para edição."));

        //Capturar os dados da requisição
        contato.setNome(request.nome());
        contato.setEmail(request.email());

        //Salvar no banco de dados
        contatoRepository.save(contato);

        //Retornar os dados da resposta
        return toResponse(contato);
    }

    public ContatoResponse excluir(Integer id) {

        //Buscar o contato no banco de dados através do ID
        var contato = contatoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contato não encontrado para exclusão."));

        //Excluir no banco de dados
        contatoRepository.delete(contato);

        //Retornar os dados da resposta
        return toResponse(contato);
    }

    public Page<ContatoResponse> consultar(int pagina, int tamanho) {
        //Definir um tamanho máximo de 20
        if(tamanho > 20)
            tamanho = 20;

        //Criando a regra de paginação (pagina | tamanho | ordenação)
        var paginacao = PageRequest.of(pagina, tamanho, Sort.by("nome").ascending());

        //Executando a consulta no repositório e já copiar os dados
        //de cada contato obtido para um objeto ContatoResponse
        return contatoRepository.findAll(paginacao)
                .map(this::toResponse);
    }

    public ContatoResponse obterPorId(Integer id) {

        //Buscar o contato baseado no ID
        var contato = contatoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contato não encontrado."));

        //Retornar os dados
        return toResponse(contato);
    }

    private ContatoResponse toResponse(Contato contato) {
        return new ContatoResponse(
            contato.getId(),
            contato.getNome(),
            contato.getEmail()
        );
    }
}
