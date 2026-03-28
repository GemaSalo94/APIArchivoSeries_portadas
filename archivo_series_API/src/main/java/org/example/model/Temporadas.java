package org.example.model;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Temporadas {
    private String numTemporada;
    private List<Capitulos> capitulos;
    private String puntuacion;
}
