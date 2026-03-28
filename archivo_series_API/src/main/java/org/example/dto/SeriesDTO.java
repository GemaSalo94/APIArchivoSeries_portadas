package org.example.dto;

import org.example.model.Temporadas;

import java.util.List;

import lombok.*;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeriesDTO {
    private String id;
    private String nombre;
    private String puntuacion;
    private List<Temporadas> temporadas;
    private String seguidorUsername;
    private String rutaPortada;
}
