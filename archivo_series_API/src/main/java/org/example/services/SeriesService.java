package org.example.services;

import org.example.dto.SeriesDTO;
import org.example.model.Series;
import org.example.model.Temporadas;
import org.example.model.Usuario;
import org.example.repositories.SeriesRepository;
import org.example.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SeriesService {
    @Autowired
    private SeriesRepository seriesRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<SeriesDTO> findAll() {
        List<Series> Series = seriesRepository.findAll();
        List<SeriesDTO> SeriesDTO = new ArrayList<>();

        Series.forEach(series -> {
            SeriesDTO.add(convertToDTO(series));
        });
        return SeriesDTO;
    }
    public Optional<SeriesDTO> findById(String id){
        return seriesRepository.findById(id)
                .map(series -> convertToDTO(series));
    }
    public SeriesDTO save(SeriesDTO seriesDTO){
        Series serie;

        // 1. Rescatamos la serie si existe, o creamos una nueva
        if (seriesDTO.getId() != null && seriesRepository.existsById(seriesDTO.getId())) {
            serie = seriesRepository.findById(seriesDTO.getId()).get();
        } else {
            serie = new Series();
        }

        // 2. Actualizamos los datos básicos y la foto
        serie.setNombre(seriesDTO.getNombre());
        serie.setTemporadas(seriesDTO.getTemporadas());
        serie.setPuntuacion(seriesDTO.getPuntuacion());
        serie.setRutaPortada(seriesDTO.getRutaPortada());

        // 3. Solo asignamos el seguidor si realmente viene en el DTO
        if (seriesDTO.getSeguidorUsername() != null && !seriesDTO.getSeguidorUsername().isEmpty()) {
            Optional<Usuario> seguidorOpt = usuarioRepository.findByUsername(seriesDTO.getSeguidorUsername());
            if (seguidorOpt.isPresent()) {
                serie.setSeguidor(seguidorOpt.get());
            }
        }

        // 4. ¡A guardar!
        Series savedSerie = seriesRepository.save(serie);

        return convertToDTO(savedSerie);
    }
    public void deleteById(String id){
        seriesRepository.deleteById(id);
    }
    public List<SeriesDTO> findBySeguidor(String seguidorUsername){
        Optional<Usuario> seguidorOpt = usuarioRepository.findByUsername(seguidorUsername);

        if (seguidorOpt.isPresent()){
            Usuario seguidor = seguidorOpt.get();
            List<SeriesDTO> seriesDTO = new ArrayList<>();
            seriesRepository.findBySeguidor(seguidor).forEach(series -> {
                seriesDTO.add(convertToDTO(series));
            });
            return seriesDTO;
        }
        return List.of();
    }

    public boolean addTemporada (String seriesId, Temporadas temporadas) {
        Optional<Series> seriesOpt = seriesRepository.findById(seriesId);

        if (seriesOpt.isPresent()) {
            Series series = seriesOpt.get();

            //inicializar la lista si es null
            if (series.getTemporadas() == null) {
                series.setTemporadas(new ArrayList<>());
            }
            series.getTemporadas().add(temporadas);
            seriesRepository.save(series);
            return true;


        }
        return false;
    }
    public List<Temporadas> getTemporadas(String seriesId){
        Optional<Series> seriesOpt = seriesRepository.findById(seriesId);

        if (seriesOpt.isPresent()){
            Series series = seriesOpt.get();
            return series.getTemporadas() != null ? series.getTemporadas() : List.of();
        }
        return List.of();
    }
    public boolean removeTemporadas(String seriesId,String numTemporadas){
        Optional<Series> seriesOpt = seriesRepository.findById(seriesId);

        if (seriesOpt.isPresent()){
            Series series = seriesOpt.get();

            if (series.getTemporadas() != null){
                boolean eliminado = series.getTemporadas()
                        .removeIf(t -> t.getNumTemporada().equals(numTemporadas));
                if (eliminado){
                    seriesRepository.save(series);
                    return true;
                }
            }
        }
        return false;
    }
    public SeriesDTO convertToDTO(Series series){
        SeriesDTO dto = new SeriesDTO();
        dto.setId(series.getId());
        dto.setNombre(series.getNombre());
        dto.setPuntuacion(series.getPuntuacion());
        dto.setTemporadas(series.getTemporadas());
        dto.setRutaPortada(series.getRutaPortada());

        Usuario seguidor = series.getSeguidor();
        if (seguidor != null){
            dto.setSeguidorUsername(seguidor.getUsername());
        }
        return dto;
    }
}
