package org.udesc.fittrack.security;

import org.udesc.fittrack.regra.Datas;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.udesc.fittrack.domain.Usuario;
import org.udesc.fittrack.exception.ErroResposta;
import org.udesc.fittrack.repository.UsuarioRepository;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public class AutenticacaoFilter implements Filter {

    public static final String USUARIO_LOGADO = "usuarioLogado";
    private static final String BASE = "/api/v1";

    private final JwtService jwt;
    private final UsuarioRepository usuarios;
    private final ObjectMapper mapper;

    public AutenticacaoFilter(JwtService jwt, UsuarioRepository usuarios, ObjectMapper mapper) {
        this.jwt = jwt;
        this.usuarios = usuarios;
        this.mapper = mapper;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String caminho = req.getRequestURI();

        // login e cadastro não exigem token
        if (caminho.equals(BASE + "/auth/login") || caminho.equals(BASE + "/auth/cadastro")) {
            chain.doFilter(request, response);
            return;
        }

        Optional<Usuario> usuario = Optional.empty();
        String cabecalho = req.getHeader("Authorization");
        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
            usuario = jwt.validar(cabecalho.substring(7).trim()).flatMap(usuarios::findById);
        }
        if (usuario.isEmpty()) {
            erro(req, res, 401, "TOKEN_INVALIDO", "Sessão inválida ou expirada. Entre novamente.");
            return;
        }
        Usuario u = usuario.get();
        req.setAttribute(USUARIO_LOGADO, u);
        chain.doFilter(request, response);
    }

    private void erro(HttpServletRequest req, HttpServletResponse res, int status, String codigo, String mensagem)
            throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getWriter(), new ErroResposta(OffsetDateTime.now(Datas.FUSO), status, codigo, mensagem,
                req.getRequestURI(), List.of()));
    }
}
