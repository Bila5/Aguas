package mz.co.ndimande.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa uma factura mensal para um cliente.
 *
 * Número da factura: "{mesReferencia}/{sequencialDoMes}"
 *   Ex.: "1/1"  → Janeiro, 1ª factura do mês
 *        "3/12" → Março, 12ª factura do mês
 */
@Entity
@Table(name = "facturas",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"cliente_id", "mes_referencia", "ano_referencia"}
       ))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leitura_id")
    private Leitura leitura;

    /**
     * Mês de referência (1=Janeiro ... 12=Dezembro)
     */
    @Column(name = "mes_referencia", nullable = false)
    private Integer mesReferencia;

    @Column(name = "ano_referencia", nullable = false)
    private Integer anoReferencia;

    /**
     * Sequencial dentro do mês (1, 2, 3...) — usado no número da factura.
     * Número da factura exibido = "{mesReferencia}/{sequencialMes}"
     */
    @Column(name = "sequencial_mes", nullable = false)
    private Integer sequencialMes;

    @Column(name = "valor_consumo", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal valorConsumo = BigDecimal.ZERO;

    @Column(name = "divida_anterior", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal dividaAnterior = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal multa = BigDecimal.ZERO;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(nullable = false)
    @Builder.Default
    private boolean pago = false;

    @Column(name = "data_geracao", nullable = false)
    @Builder.Default
    private LocalDate dataGeracao = LocalDate.now();

    @Column(name = "data_vencimento")
    private LocalDate dataVencimento;

    // ── Computed: número da factura no formato "mes/seq" ────────────────────
    @Transient
    public String getNumeroFactura() {
        return mesReferencia + "/" + sequencialMes;
    }

    @Transient
    public String getNomeMes() {
        String[] meses = {"", "Janeiro", "Fevereiro", "Março", "Abril", "Maio",
                "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        return (mesReferencia >= 1 && mesReferencia <= 12) ? meses[mesReferencia] : "?";
    }
}
