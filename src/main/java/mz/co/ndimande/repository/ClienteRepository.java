package mz.co.ndimande.repository;

import mz.co.ndimande.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCodigoCliente(String codigoCliente);

    boolean existsByCodigoCliente(String codigoCliente);

    @Query("SELECT c FROM Cliente c WHERE " +
           "LOWER(c.nome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(c.codigoCliente) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<Cliente> buscar(@Param("termo") String termo);

    List<Cliente> findByAtivoTrueOrderByNomeAsc();
}
