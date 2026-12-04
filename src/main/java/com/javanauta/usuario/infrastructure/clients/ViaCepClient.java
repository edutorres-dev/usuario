
package com.javanauta.usuario.infrastructure.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Cliente Feign responsável por realizar requisições à API ViaCEP.
@FeignClient(name = "via-cep", url = "${viacep.url}")
public interface ViaCepClient {

    // Define o endpoint utilizado para consultar um endereço pelo CEP.
    @GetMapping("/ws/{cep}/json/")
    ViaCepDTO buscaDadosEndereco(@PathVariable("cep") String cep);

}
