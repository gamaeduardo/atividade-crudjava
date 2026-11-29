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
@Table(name = "mudanca")
@Getter
@Setter
public class MudancaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mudanca")
    private Integer idMudanca;

    @Column(name = "id_orcamento", nullable = false)
    private Integer idOrcamento;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Column(name = "data_mudanca", nullable = false)
    private LocalDateTime dataMudanca;

    /**
     * Status da mudança:
     * 1 = Agendada, 2 = Em andamento, 3 = Concluída, 4 = Cancelada.
     */
    @Column(name = "status", nullable = false)
    private Integer status;

    @Column(name = "observacoes", length = 500)
    private String observacoes;

    /**
     * Construtor padrão exigido pelo JPA e pelo Jackson (conversão do JSON).
     */
    public MudancaEntity() {
    }

    public MudancaEntity(LocalDateTime dataMudanca, Integer idMudanca, Integer idOrcamento, String observacoes,
            Integer status) {
        this.dataMudanca = dataMudanca;
        this.idMudanca = idMudanca;
        this.idOrcamento = idOrcamento;
        this.status = status;
        this.observacoes = observacoes;
    }

}
