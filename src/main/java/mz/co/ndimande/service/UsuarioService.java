package mz.co.ndimande.service;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Usuario;
import mz.co.ndimande.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public List<Usuario> listarTodos() {
        return repo.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));
    }

    @Transactional
    public Usuario criar(String nomeUsuario, String senha, Usuario.Nivel nivel) {
        if (repo.existsByNomeUsuario(nomeUsuario)) {
            throw new RuntimeException("Já existe um utilizador com esse nome de utilizador.");
        }
        if (senha.length() < 6) {
            throw new RuntimeException("A senha deve ter pelo menos 6 caracteres.");
        }
        Usuario u = Usuario.builder()
                .nomeUsuario(nomeUsuario)
                .senha(encoder.encode(senha))
                .nivel(nivel)
                .ativo(true)
                .build();
        return repo.save(u);
    }

    @Transactional
    public void alterar(Long id, String novoNome, Usuario.Nivel nivel, String novaSenha, Long idActual) {
        Usuario u = buscarPorId(id);

        // Verificar duplicado de nome (excluindo o próprio)
        repo.findByNomeUsuario(novoNome).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new RuntimeException("Já existe um utilizador com esse nome.");
            }
        });

        u.setNomeUsuario(novoNome);
        u.setNivel(nivel);

        if (novaSenha != null && !novaSenha.isBlank()) {
            if (novaSenha.length() < 6) throw new RuntimeException("Nova senha deve ter ≥ 6 caracteres.");
            u.setSenha(encoder.encode(novaSenha));
        }
        repo.save(u);
    }

    @Transactional
    public void toggleAtivo(Long id, Long idActual) {
        if (id.equals(idActual)) {
            throw new RuntimeException("Não pode desactivar o seu próprio utilizador.");
        }
        Usuario u = buscarPorId(id);
        u.setAtivo(!u.isAtivo());
        repo.save(u);
    }

    @Transactional
    public void eliminar(Long id, Long idActual) {
        if (id.equals(idActual)) {
            throw new RuntimeException("Não pode eliminar o seu próprio utilizador.");
        }
        repo.deleteById(id);
    }

    public void criarAdminInicial() {
        if (!repo.existsByNomeUsuario("admin")) {
            criar("zizas", "zizas2012", Usuario.Nivel.ADMIN);
        }
    }
}
