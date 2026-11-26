package org.udesc.fittrack.dto;

import org.udesc.fittrack.domain.Usuario;
import jakarta.validation.constraints.*;
import org.udesc.fittrack.regra.SenhaPolicy;

import java.time.OffsetDateTime;

public final class AuthDto {

    private AuthDto() { }

    public record CadastroRequest(
            @NotBlank(message = "Informe o nome.") @Size(max = 100, message = "Use no máximo 100 caracteres.") String nome,
            @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") @Size(max = 120) String email,
            @NotBlank(message = "Informe a senha.") @Pattern(regexp = SenhaPolicy.REGEX, message = SenhaPolicy.MENSAGEM) String senha,
            @NotBlank(message = "Confirme a senha.") String confirmacaoSenha,
            @AssertTrue(message = "É preciso aceitar os termos de uso.") boolean aceiteTermos,
            @AssertTrue(message = "É preciso consentir com o tratamento de dados de saúde.") boolean consentimentoDadosSaude) { }

    public record LoginRequest(
            @NotBlank(message = "Informe o e-mail.") String email,
            @NotBlank(message = "Informe a senha.") String senha) { }

    public record UsuarioResposta(Integer id, String nome, String email) {
        public static UsuarioResposta de(Usuario u) {
            return new UsuarioResposta(u.getId(), u.getNome(), u.getEmail());
        }
    }

    public record AuthResposta(String token, OffsetDateTime expiraEm, UsuarioResposta usuario) { }
}
