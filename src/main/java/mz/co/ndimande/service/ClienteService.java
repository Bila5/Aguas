package mz.co.ndimande.service;

import lombok.RequiredArgsConstructor;
import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repo;

    public List<Cliente> listarActivos() {
        return repo.findByAtivoTrueOrderByNomeAsc();
    }

    public List<Cliente> listarTodos() {
        return repo.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
    }

    public Cliente buscarPorCodigo(String codigo) {
        return repo.findByCodigoCliente(codigo)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com código: " + codigo));
    }

    public List<Cliente> buscar(String termo) {
        return repo.buscar(termo);
    }

    @Transactional
    public Cliente cadastrar(String nome, String contacto, String codigoCliente, String documento) {
        if (repo.existsByCodigoCliente(codigoCliente)) {
            throw new RuntimeException("Já existe um cliente com o código " + codigoCliente);
        }
        Cliente c = Cliente.builder()
                .nome(nome.trim())
                .contacto(contacto)
                .codigoCliente(codigoCliente.trim().toUpperCase())
                .documento(documento)
                .ativo(true)
                .build();
        return repo.save(c);
    }

    @Transactional
    public Cliente actualizar(Long id, String nome, String contacto, String documento) {
        Cliente c = buscarPorId(id);
        c.setNome(nome.trim());
        c.setContacto(contacto);
        c.setDocumento(documento);
        return repo.save(c);
    }

    @Transactional
    public void toggleActivo(Long id) {
        Cliente c = buscarPorId(id);
        c.setAtivo(!c.isAtivo());
        repo.save(c);
    }
}
