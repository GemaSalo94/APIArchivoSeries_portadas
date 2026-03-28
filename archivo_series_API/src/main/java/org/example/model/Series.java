package org.example.model;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Document(collection = "series")
public class Series {

    @Id
    private String id;
    private String nombre;
    private String puntuacion;
    private List<Temporadas> temporadas;
    private String rutaPortada;
    @DBRef
    private Usuario seguidor;

    public Series(String nombre, String puntuacion, Usuario seguidor) {
        this.nombre = nombre;
        this.puntuacion = puntuacion;
        this.seguidor = seguidor;
    }
}