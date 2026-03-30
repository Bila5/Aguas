package mz.co.ndimande.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "leituras")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Leitura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(name = "data_leitura", nullable = false)
    private LocalDate dataLeitura;

    @Column(name = "leitura_anterior", nullable = false)
    private Integer leituraAnterior;

    @Column(name = "leitura_atual", nullable = false)
    private Integer leituraAtual;

    @Column(nullable = false)
    private Integer consumo;

    /** Valor apenas do consumo (sem multa, sem dívida anterior) */
    @Column(name = "valor_consumo", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorConsumo;

    /** Mês de referência da leitura: 1=Jan ... 12=Dez */
    @Column(name = "mes_referencia", nullable = false)
    private Integer mesReferencia;

    @Column(name = "ano_referencia", nullable = false)
    private Integer anoReferencia;
}
