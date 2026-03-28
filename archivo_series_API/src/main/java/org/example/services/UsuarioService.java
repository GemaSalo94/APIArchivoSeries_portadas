package org.example.services;

import org.example.dto.UsuarioDTO;
import org.example.model.Usuario;
import org.example.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Usuario> findAll(){
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> findById(String id){
        return usuarioRepository.findById(id);
    }
    public Optional<Usuario> findByEmail(String email){
        return usuarioRepository.findByEmail(email);
    }

    public Optional<Usuario> findByUsername(String username){
        return usuarioRepository.findByUsername(username);
    }
    public Usuario save(Usuario usuario){
        return usuarioRepository.save(usuario);
    }
    public void deleteById(String id){
        usuarioRepository.deleteById(id);
    }
    public UsuarioDTO convertToDTO(Usuario usuario){
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setEmail(usuario.getEmail());
        dto.setUsername(usuario.getUsername());
        return dto;
    }

}
