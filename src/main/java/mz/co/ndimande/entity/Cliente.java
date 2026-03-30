package mz.co.ndimande.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 20)
    private String contacto;

    @Column(name = "codigo_cliente", nullable = false, unique = true, length = 30)
    private String codigoCliente;

    @Column(length = 30)
    private String documento;

    @Column(name = "data_registo")
    @Builder.Default
    private LocalDate dataRegisto = LocalDate.now();

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;
}
