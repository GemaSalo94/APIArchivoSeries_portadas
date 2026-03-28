package org.example.controllers;

import org.example.dto.UsuarioDTO;
import org.example.model.Usuario;
import org.example.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/usuarios")
public class UsuarioController {
    @Autowired
    private UsuarioService usuarioService;
     //Listar todos los usuarios
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> getAllUsuarios(){
        List<UsuarioDTO> usuarios = new ArrayList<>();

        usuarioService.findAll().forEach(usuario -> {
            UsuarioDTO dto = usuarioService.convertToDTO(usuario);
            usuarios.add(dto);
        });
        return ResponseEntity.ok(usuarios);
    }
    //obtener usuario por id
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO>getUsuarioById(@PathVariable String id){
        Optional<Usuario> usuarioOpt = usuarioService.findById(id);
        if (usuarioOpt.isPresent()){
            UsuarioDTO dto = usuarioService.convertToDTO(usuarioOpt.get());
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }
    //obtener usuario por su username
    @GetMapping("/username/{username}")
    public ResponseEntity<UsuarioDTO>getUsuarioByUsername(@PathVariable String username){
        Optional<Usuario> usuarioOpt = usuarioService.findByUsername(username);
        if (usuarioOpt.isPresent()){
            UsuarioDTO dto = usuarioService.convertToDTO(usuarioOpt.get());
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }
    //Crear usuario
    @PostMapping
    public ResponseEntity<UsuarioDTO> createUsuario(@RequestBody Usuario usuario){
        Usuario savedUsuario = usuarioService.save(usuario);
        UsuarioDTO dto = usuarioService.convertToDTO(savedUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
    //Actualizar usuario
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> updateUsuario(@PathVariable String id,@RequestBody Usuario usuario){
        Optional<Usuario> usuarioOpt = usuarioService.findById(id);

        if (usuarioOpt.isPresent()){
            usuario.setId(id);
            Usuario updateUsuario = usuarioService.save(usuario);
            UsuarioDTO dto = usuarioService.convertToDTO(updateUsuario);
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }

    //Borrar usuario por id
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable String id){
        Optional<Usuario> usuarioOpt = usuarioService.findById(id);

        if (usuarioOpt.isPresent()){
            usuarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
