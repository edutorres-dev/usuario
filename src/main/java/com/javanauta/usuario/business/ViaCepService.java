package com.javanauta.usuario.business;

import com.javanauta.usuario.infrastructure.clients.ViaCepClient;
import com.javanauta.usuario.infrastructure.clients.ViaCepDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

// Service responsável pelas operações relacionadas à consulta de CEP.
@Service
@RequiredArgsConstructor
public class ViaCepService {

    // Cliente Feign responsável pela comunicação com a API ViaCEP.
    private final ViaCepClient client;

    // Consulta os dados de endereço utilizando o CEP informado.
    public ViaCepDTO buscarDadosEndereco(String cep){
        return client.buscaDadosEndereco(processarCep(cep));

    }

    // Remove caracteres de formatação e valida o CEP informado.
    private String processarCep(String cep){
        String cepFormatado = cep.replace(" ","").replace("-","");

        // Verifica se o CEP contém apenas números e possui 8 dígitos.
        if(!cepFormatado.matches("\\d+") || !Objects.equals(cepFormatado.length(),8)){
            throw new IllegalArgumentException("O cep contém caracteres inválidos , favor verificar");

        }

        // Retorna o CEP validado e sem caracteres de formatação.
        return  cepFormatado;
    }
}
