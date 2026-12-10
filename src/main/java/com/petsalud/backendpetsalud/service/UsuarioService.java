package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.UsuarioDto;
import com.petsalud.backendpetsalud.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    Usuario registrarUsuario(Usuario usuario);
    Optional<UsuarioDto> obtenerUsuarioPorId(Long id);
    Optional<UsuarioDto> obtenerUsuarioPorEmail(String email);
    UsuarioDto actualizarUsuario(Long id, Usuario usuario);
    void eliminarUsuario(Long id);
    List<UsuarioDto> listarUsuarios();
    boolean checkForPet(String username, Long id);
}
