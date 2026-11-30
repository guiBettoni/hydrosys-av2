package com.bettoni.av1.models;

import jakarta.persistence.*;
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
@Table(name = Sensor.TABLE_NAME)
public class Sensor implements Serializable {

    public static final String TABLE_NAME = "sensor";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, length = 36)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID id;

    @Column(length = 50, nullable = false, unique = true)
    private String identificado;

    @Column(length = 20, nullable = false)
    @Builder.Default
    private String status = "ATIVO";

    @Column(nullable = false)
    @Builder.Default
    private Integer intervaloColeta = 5;
}
