package com.transporte.guias.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "guias_despacho")
@Data
public class GuiaDespacho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String numeroGuia;

    @NotBlank
    private String transportista;

    @NotBlank
    private String destinatario;

    private String direccionDestino;

    private String descripcionCarga;

    private Double pesoCarga;

    private LocalDate fechaDespacho;

    @Enumerated(EnumType.STRING)
    private EstadoGuia estado = EstadoGuia.PENDIENTE;

    private String archivoS3Key;

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private LocalDateTime fechaModificacion;

    public enum EstadoGuia {
        PENDIENTE, EN_TRANSITO, ENTREGADO, CANCELADO
    }
}
