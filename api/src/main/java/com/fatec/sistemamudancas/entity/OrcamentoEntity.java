package com.fatec.sistemamudancas.entity;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "orcamento")
@Getter
@Setter
public class OrcamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_orcamento")
    private Integer idOrcamento;

    @Column(name = "id_cliente", nullable = false)
    private Integer idCliente;

    @Column(name = "endereco_destino", nullable = false, length = 255)
    private String enderecoDestino;

    @Column(name = "valor_estimado", nullable = false)
    private Double valorEstimado;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Column(name = "data_orcamento", nullable = false)
    private LocalDateTime dataOrcamento;

    /**
     * Construtor padrão exigido pelo JPA e pelo Jackson (conversão do JSON).
     */
    public OrcamentoEntity() {
    }

    public OrcamentoEntity(Integer idOrcamento, Integer idCliente, String enderecoDestino, Double valorEstimado,
            LocalDateTime dataOrcamento) {
        this.idOrcamento = idOrcamento;
        this.idCliente = idCliente;
        this.enderecoDestino = enderecoDestino;
        this.valorEstimado = valorEstimado;
        this.dataOrcamento = dataOrcamento;
    }

}
