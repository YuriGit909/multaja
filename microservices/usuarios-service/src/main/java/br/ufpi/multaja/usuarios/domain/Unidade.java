package br.ufpi.multaja.usuarios.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Não há cadastro pela API: os dados vêm do seed
@Entity
@Table(name = "unidades")
public class Unidade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ex.: "Bloco A - 101" */
    @Column(nullable = false, unique = true)
    private String identificacao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Usuario proprietario;

    protected Unidade() {
        // exigido pelo JPA
    }

    public Unidade(String identificacao, Usuario proprietario) {
        this.identificacao = identificacao;
        this.proprietario = proprietario;
    }

    public Long getId() {
        return id;
    }

    public String getIdentificacao() {
        return identificacao;
    }

    public Usuario getProprietario() {
        return proprietario;
    }
}
