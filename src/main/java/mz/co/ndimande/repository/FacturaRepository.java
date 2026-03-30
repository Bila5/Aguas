package mz.co.ndimande.repository;

import mz.co.ndimande.entity.Cliente;
import mz.co.ndimande.entity.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FacturaRepository extends JpaRepository<Factura, Long> {

    Optional<Factura> findByClienteAndMesReferenciaAndAnoReferencia(
            Cliente cliente, Integer mes, Integer ano);

    List<Factura> findByClienteOrderByAnoReferenciaDescMesReferenciaDesc(Cliente cliente);

    List<Factura> findByClienteAndPagoFalseOrderByMesReferenciaAsc(Cliente cliente);

    List<Factura> findByPagoFalse();

    /** Maior sequencial do mês/ano para gerar o próximo número de factura */
    @Query("SELECT COALESCE(MAX(f.sequencialMes), 0) FROM Factura f " +
           "WHERE f.mesReferencia = :mes AND f.anoReferencia = :ano")
    Integer maxSequencialDoMes(@Param("mes") Integer mes, @Param("ano") Integer ano);

    @Query("SELECT COALESCE(SUM(f.valorTotal), 0) FROM Factura f " +
           "WHERE f.cliente = :c AND f.pago = false")
    java.math.BigDecimal totalDividaPorCliente(@Param("c") Cliente cliente);

    @Query("SELECT COALESCE(SUM(f.valorTotal), 0) FROM Factura f WHERE f.pago = false")
    java.math.BigDecimal totalDividaGlobal();
}
