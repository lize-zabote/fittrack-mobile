package org.udesc.fittrack.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.udesc.fittrack.domain.Usuario;
import org.udesc.fittrack.dto.AuthDto.*;
import org.udesc.fittrack.exception.CampoErro;
import org.udesc.fittrack.exception.NegocioException;
import org.udesc.fittrack.regra.Datas;
import org.udesc.fittrack.repository.UsuarioRepository;
import org.udesc.fittrack.security.JwtService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResposta cadastrar(CadastroRequest r) {
        if (!r.senha().equals(r.confirmacaoSenha())) {
            throw NegocioException.validacao("confirmacaoSenha", "As senhas não conferem.");
        }
        String email = r.email().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new NegocioException(HttpStatus.CONFLICT, "EMAIL_DUPLICADO", "E-mail já cadastrado.",
                    List.of(new CampoErro("email", "Este e-mail já está em uso.")));
        }
        Usuario u = new Usuario();
        u.setNome(r.nome().trim());
        u.setEmail(email);
        u.setSenhaHash(encoder.encode(r.senha()));
        u.setConsentimentoEm(LocalDateTime.now(Datas.FUSO));
        u.setCriadoEm(LocalDateTime.now(Datas.FUSO));
        usuarios.save(u);
        return resposta(u);
    }

    @Transactional(readOnly = true)
    public AuthResposta login(LoginRequest r) {
        Usuario u = usuarios.findByEmailIgnoreCase(r.email().trim())
                .filter(c -> encoder.matches(r.senha(), c.getSenhaHash()))
                .orElseThrow(() -> new NegocioException(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS",
                        "E-mail ou senha incorretos."));
        return resposta(u);
    }

    private AuthResposta resposta(Usuario u) {
        JwtService.TokenEmitido token = jwt.emitir(u);
        return new AuthResposta(token.token(), token.expiraEm(), UsuarioResposta.de(u));
    }
}
