package com.transporte.guias.service;

import com.transporte.guias.entity.GuiaDespacho;
import com.transporte.guias.repository.GuiaDespachoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GuiaDespachoService {

    private final GuiaDespachoRepository repository;
    private final S3Service s3Service;

    public GuiaDespacho crearGuia(GuiaDespacho guia) {
        guia.setNumeroGuia("GD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        guia.setFechaCreacion(LocalDateTime.now());
        return repository.save(guia);
    }

    public String subirGuiaS3(Long id, MultipartFile archivo) throws IOException {
        GuiaDespacho guia = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Guía no encontrada con id: " + id));

        String key = "guias/" + id + "/" + archivo.getOriginalFilename();
        s3Service.subirArchivo(archivo, key);

        guia.setArchivoS3Key(key);
        guia.setFechaModificacion(LocalDateTime.now());
        repository.save(guia);

        return key;
    }

    public byte[] descargarGuia(Long id) {
        GuiaDespacho guia = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Guía no encontrada con id: " + id));

        if (guia.getArchivoS3Key() == null) {
            throw new RuntimeException("La guía no tiene archivo adjunto en S3");
        }

        return s3Service.descargarArchivo(guia.getArchivoS3Key());
    }

    public GuiaDespacho actualizarGuia(Long id, GuiaDespacho datosActualizados) {
        GuiaDespacho guia = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Guía no encontrada con id: " + id));

        guia.setTransportista(datosActualizados.getTransportista());
        guia.setDestinatario(datosActualizados.getDestinatario());
        guia.setDireccionDestino(datosActualizados.getDireccionDestino());
        guia.setDescripcionCarga(datosActualizados.getDescripcionCarga());
        guia.setPesoCarga(datosActualizados.getPesoCarga());
        guia.setFechaDespacho(datosActualizados.getFechaDespacho());
        guia.setEstado(datosActualizados.getEstado());
        guia.setFechaModificacion(LocalDateTime.now());

        return repository.save(guia);
    }

    public void eliminarGuia(Long id) {
        GuiaDespacho guia = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Guía no encontrada con id: " + id));

        if (guia.getArchivoS3Key() != null) {
            s3Service.eliminarArchivo(guia.getArchivoS3Key());
        }

        repository.deleteById(id);
    }

    public List<GuiaDespacho> consultarPorTransportistaYFecha(String transportista, LocalDate fecha) {
        if (transportista != null && fecha != null) {
            return repository.findByTransportistaAndFechaDespacho(transportista, fecha);
        } else if (transportista != null) {
            return repository.findByTransportista(transportista);
        } else if (fecha != null) {
            return repository.findByFechaDespacho(fecha);
        }
        return repository.findAll();
    }

    public List<GuiaDespacho> listarTodas() {
        return repository.findAll();
    }
}
