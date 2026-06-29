package com.transporte.guias.controller;

import com.transporte.guias.entity.GuiaDespacho;
import com.transporte.guias.service.GuiaDespachoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/guias")
@RequiredArgsConstructor
public class GuiaDespachoController {

    private final GuiaDespachoService service;

    // POST /api/guias - Crear guía de despacho
    @PostMapping
    public ResponseEntity<GuiaDespacho> crearGuia(@RequestBody GuiaDespacho guia) {
        return ResponseEntity.ok(service.crearGuia(guia));
    }

    // POST /api/guias/{id}/subir - Subir archivo PDF a S3
    @PostMapping("/{id}/subir")
    public ResponseEntity<String> subirGuia(@PathVariable Long id,
                                            @RequestParam("archivo") MultipartFile archivo) throws IOException {
        String key = service.subirGuiaS3(id, archivo);
        return ResponseEntity.ok("Archivo subido exitosamente. Key S3: " + key);
    }

    // GET /api/guias/{id}/descargar - Descargar guía desde S3
    @GetMapping("/{id}/descargar")
    public ResponseEntity<byte[]> descargarGuia(@PathVariable Long id) {
        byte[] contenido = service.descargarGuia(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=guia-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }

    // PUT /api/guias/{id} - Actualizar guía
    @PutMapping("/{id}")
    public ResponseEntity<GuiaDespacho> actualizarGuia(@PathVariable Long id,
                                                        @RequestBody GuiaDespacho guia) {
        return ResponseEntity.ok(service.actualizarGuia(id, guia));
    }

    // DELETE /api/guias/{id} - Eliminar guía
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarGuia(@PathVariable Long id) {
        service.eliminarGuia(id);
        return ResponseEntity.ok("Guía eliminada exitosamente");
    }

    // GET /api/guias - Listar todas las guías
    @GetMapping
    public ResponseEntity<List<GuiaDespacho>> listarGuias() {
        return ResponseEntity.ok(service.listarTodas());
    }

    // GET /api/guias/consultar?transportista=X&fecha=YYYY-MM-DD
    @GetMapping("/consultar")
    public ResponseEntity<List<GuiaDespacho>> consultarGuias(
            @RequestParam(required = false) String transportista,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(service.consultarPorTransportistaYFecha(transportista, fecha));
    }
}
