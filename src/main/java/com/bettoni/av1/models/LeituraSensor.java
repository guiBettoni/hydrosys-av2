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

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = LeituraSensor.TABLE_NAME)
public class LeituraSensor implements Serializable {

    public static final String TABLE_NAME = "leitura_sensor";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, length = 36)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID id;

    @Column(name = "valorDistanciaCm", nullable = false)
    private Float valorDistanciaCm;

    @Column(name = "nivelAguaCm", nullable = false)
    private Float nivelAguaCm;

    @Column(name = "dataHora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    @Builder.Default
    private Boolean valida = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean simulacao = false;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "sensor_id", nullable = false)
    private Sensor sensor;
}
