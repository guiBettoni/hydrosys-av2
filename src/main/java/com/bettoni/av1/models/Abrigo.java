package com.bettoni.av1.models;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.io.Serializable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = Abrigo.TABLE_NAME)
public class Abrigo implements Serializable {

    public static final String TABLE_NAME = "abrigo";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, length = 36)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 100, nullable = false)
    private String bairro;

    @Column(nullable = false)
    private Integer capacidadeTotal;

    @Column(nullable = false)
    @Builder.Default
    private Integer ocupacaoAtual = 0;

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;

    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "endereco_id", nullable = false, unique = true)
    private Endereco endereco;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

}
