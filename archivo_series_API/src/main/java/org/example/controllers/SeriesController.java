package org.example.controllers;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.SeriesDTO;
import org.example.model.Temporadas;
import org.example.services.SeriesService;
import org.example.services.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/series")
public class SeriesController {
    @Autowired
    private SeriesService seriesService;
    @Autowired
    private StorageService storageService;

    //Listar todas las series
    @GetMapping
    public ResponseEntity<List<SeriesDTO>> getAllSeries(){
        List<SeriesDTO> series = seriesService.findAll();
        return ResponseEntity.ok(series);

    }
    //obtener series por id
    @GetMapping("/{id}")
    public ResponseEntity<SeriesDTO> getSeriesById(@PathVariable String id){
        Optional<SeriesDTO> seriesOpt = seriesService.findById(id);
        return seriesOpt
                .map(series-> ResponseEntity.ok(series))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    //Crear serie
    @PostMapping
    public ResponseEntity<SeriesDTO> createSeries(@RequestBody SeriesDTO series){
        SeriesDTO savedSerie = seriesService.save(series);
        if (savedSerie != null){
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSerie);
        }
        return ResponseEntity.badRequest().build();
    }
    //Actualizar serie
    @PutMapping("/{id}")
    public ResponseEntity<SeriesDTO> updateSerie(@PathVariable String id, @RequestBody SeriesDTO seriesDTO){
        if (seriesService.findById(id).isPresent()){
            seriesDTO.setId(id);
            SeriesDTO seriesUpdated = seriesService.save(seriesDTO);
            return ResponseEntity.ok(seriesUpdated);
        }
        return ResponseEntity.notFound().build();
    }
    //Borrar serie
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>deleteSerie(@PathVariable String id){
        if (seriesService.findById(id).isPresent()){
            seriesService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    //Obtener todas las temporadas de una serie
    @GetMapping("/{id}/temporadas")
    public ResponseEntity<List<Temporadas>> getTemporadasBySerie(@PathVariable String id){
        List<Temporadas> temporadas = seriesService.getTemporadas(id);
        return ResponseEntity.ok(temporadas); //devolvera la lista aunque este vacia
    }
    //Añadir una tmporada a una serie
    @PostMapping("/{id}/temporadas")
    public ResponseEntity<Void> addTemporada(@PathVariable String id, @RequestBody Temporadas nuevaTemporada){
        boolean añadida = seriesService.addTemporada(id, nuevaTemporada);

        if (añadida){
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }
        //Si la serie no existe:
        return ResponseEntity.notFound().build();
    }
    //Eliminar una temporada
    @DeleteMapping("/{seriesId}/temporadas/{numTemporada}")
    public ResponseEntity<Void> removeTemporadas(@PathVariable String seriesId, @PathVariable String numTemporada){
        boolean resultado = seriesService.removeTemporadas(seriesId, numTemporada);
        if (resultado){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    //Endpoints de la portada

    // POST /api/series/{id}/portada
    @PostMapping("/{id}/portada")
    public ResponseEntity<SeriesDTO> subirPortada(
            @PathVariable String id,
            @RequestParam("file") MultipartFile foto) {

        Optional<SeriesDTO> seriesOpt = seriesService.findById(id);

        if (seriesOpt.isPresent()) {
            SeriesDTO serie = seriesOpt.get();

            // Si ya tenía portada, la borramos físicamente del disco
            if (serie.getRutaPortada() != null && !serie.getRutaPortada().isEmpty()) {
                storageService.borrar(serie.getRutaPortada());
            }

            // Guardamos la nueva imagen y obtenemos el nombre generado
            String nombreGuardado = storageService.guardar(foto);

            // Actualizamos la serie con la nueva ruta y guardamos en BD
            serie.setRutaPortada(nombreGuardado);
            SeriesDTO serieActualizada = seriesService.save(serie);

            return ResponseEntity.ok(serieActualizada);
        }

        return ResponseEntity.notFound().build();
    }

    // GET /api/series/{id}/portada
    @GetMapping("/{id}/portada")
    public ResponseEntity<Resource> getPortada(@PathVariable String id) {
        Optional<SeriesDTO> seriesOpt = seriesService.findById(id);

        if (seriesOpt.isPresent() && seriesOpt.get().getRutaPortada() != null) {
            Resource recurso = storageService.cargar(seriesOpt.get().getRutaPortada());

            MediaType mediaType = MediaTypeFactory.getMediaType(recurso)
                    .orElse(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + recurso.getFilename() + "\"")
                    .contentType(mediaType)
                    .body(recurso);
        }

        return ResponseEntity.notFound().build();
    }

    // DELETE /api/series/{id}/portada
    @DeleteMapping("/{id}/portada")
    public ResponseEntity<Void> deletePortada(@PathVariable String id) {
        Optional<SeriesDTO> seriesOpt = seriesService.findById(id);

        if (seriesOpt.isPresent() && seriesOpt.get().getRutaPortada() != null) {
            SeriesDTO serie = seriesOpt.get();

            // Borramos el archivo físico
            storageService.borrar(serie.getRutaPortada());

            // Ponemos a null la ruta en la base de datos
            serie.setRutaPortada(null);
            seriesService.save(serie);

            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }


    // --- IMPORTACIÓN Y EXPORTACIÓN JSON (Generado con IA) ---

    // GET /api/series/export/json
    @GetMapping("/export/json")
    public ResponseEntity<Resource> exportarCatalogoJson() {
        try {
            // 1. Obtenemos todas las series de la base de datos
            List<SeriesDTO> todasLasSeries = seriesService.findAll();

            // 2. Usamos ObjectMapper para convertir la lista a formato JSON
            ObjectMapper mapper = new ObjectMapper();
            byte[] jsonBytes = mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(todasLasSeries);

            // 3. Lo preparamos como un recurso para descargar
            ByteArrayResource resource = new ByteArrayResource(jsonBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"catalogo_series.json\"")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // POST /api/series/import/json
    @PostMapping("/import/json")
    public ResponseEntity<String> importarCatalogoJson(@RequestParam("file") MultipartFile file) {
        try {
            // 1. Usamos ObjectMapper para leer el archivo subido
            ObjectMapper mapper = new ObjectMapper();

            // 2. Convertimos el contenido del JSON a una lista de SeriesDTO
            List<SeriesDTO> seriesImportadas = mapper.readValue(
                    file.getInputStream(),
                    new com.fasterxml.jackson.core.type.TypeReference<List<SeriesDTO>>() {}
            );

            // 3. Guardamos cada serie en la base de datos
            for (SeriesDTO serie : seriesImportadas) {
                // Obligamos a que el ID sea null para que Spring haga un INSERT
                // y la base de datos genere uno nuevo automáticamente.
                serie.setId(null);

                seriesService.save(serie);
            }

            return ResponseEntity.ok("Catálogo importado correctamente. Se han procesado " + seriesImportadas.size() + " series.");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al importar el archivo JSON: " + e.getMessage());
        }
    }
}
