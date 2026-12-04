
package com.javanauta.usuario.infrastructure.security;

import com.javanauta.usuario.infrastructure.entity.Usuario;
import com.javanauta.usuario.infrastructure.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Serviço responsável por buscar os dados do usuário durante a autenticação.
// Implementa UserDetailsService para integrar o banco de dados ao Spring Security.
// Neste projeto, o e-mail é utilizado como identificação do usuário (username).
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    // Repository utilizado para consultar os usuários cadastrados no banco.
    @Autowired
    private UsuarioRepository usuarioRepository;

    // Método utilizado pelo Spring Security para localizar um usuário pelo username.
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // Busca o usuário no banco de dados utilizando o e-mail informado.
        // Caso não encontre, lança UsernameNotFoundException.
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));

        // Constrói um objeto UserDetails com as informações do usuário encontrado.
        // Esse objeto será utilizado pelo Spring Security no processo de autenticação.
        return org.springframework.security.core.userdetails.User

                // Define o e-mail como identificação do usuário.
                .withUsername(usuario.getEmail())

                // Informa a senha armazenada para que o Spring Security possa verificá-la.
                .password(usuario.getSenha())

                // Finaliza a construção do objeto UserDetails.
                .build();
    }
}
