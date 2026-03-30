package mz.co.ndimande.repository;

import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Leitura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface LeituraRepository extends JpaRepository<Leitura, Long> {

    List<Leitura> findByClienteOrderByDataLeituraDesc(Cliente cliente);

    @Query("SELECT l FROM Leitura l WHERE l.cliente = :c ORDER BY l.dataLeitura DESC LIMIT 1")
    Optional<Leitura> findUltimaLeitura(@Param("c") Cliente cliente);

    @Query("SELECT l FROM Leitura l WHERE l.cliente = :c ORDER BY l.dataLeitura DESC LIMIT 2")
    List<Leitura> findUltimasDuasLeituras(@Param("c") Cliente cliente);

    boolean existsByClienteAndMesReferenciaAndAnoReferencia(
            Cliente cliente, Integer mes, Integer ano);

    Optional<Leitura> findByClienteAndMesReferenciaAndAnoReferencia(
            Cliente cliente, Integer mes, Integer ano);
}
