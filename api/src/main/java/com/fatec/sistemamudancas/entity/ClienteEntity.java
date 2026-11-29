package com.fatec.sistemamudancas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "cliente")
@Getter
@Setter
public class ClienteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "nome_cliente", nullable = false, length = 150)
    private String nomeCliente;

    @Column(name = "cpf", nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(name = "telefone", length = 20)
    private String telefone;

    @Column(name = "endereco_origem", length = 255)
    private String enderecoOrigem;

    /**
     * Construtor padrão exigido pelo JPA e pelo Jackson (conversão do JSON).
     */
    public ClienteEntity() {
    }

    public ClienteEntity(String cpf, String enderecoOrigem, Integer idCliente, String nomeCliente, String telefone) {
        this.cpf = cpf;
        this.enderecoOrigem = enderecoOrigem;
        this.idCliente = idCliente;
        this.nomeCliente = nomeCliente;
        this.telefone = telefone;
    }

}
