package mz.co.ndimande.repository;

import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByClienteOrderByDataPagamentoDesc(Cliente cliente);

    @Query("SELECT p FROM Pagamento p WHERE p.cliente = :c ORDER BY p.dataPagamento DESC LIMIT 1")
    Optional<Pagamento> findUltimoPagamento(@Param("c") Cliente cliente);

    @Query("SELECT COALESCE(SUM(p.valorPago), 0) FROM Pagamento p " +
           "WHERE p.dataPagamento BETWEEN :inicio AND :fim")
    BigDecimal totalRecebidoNoPeriodo(@Param("inicio") LocalDateTime inicio,
                                      @Param("fim") LocalDateTime fim);

    @Query("SELECT p FROM Pagamento p JOIN FETCH p.cliente c " +
           "WHERE p.dataPagamento BETWEEN :inicio AND :fim " +
           "ORDER BY p.dataPagamento DESC")
    List<Pagamento> findPagamentosNoPeriodo(@Param("inicio") LocalDateTime inicio,
                                             @Param("fim") LocalDateTime fim);
}
