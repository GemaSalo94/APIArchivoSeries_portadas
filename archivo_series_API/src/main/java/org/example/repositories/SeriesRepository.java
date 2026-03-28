package org.example.repositories;

import org.example.model.Series;
import org.example.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeriesRepository extends MongoRepository<Series, String> {
    Optional<Series> findByNombre(String nombre);
    List<Series> findBySeguidor(Usuario seguidor);
}
