package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.MascotaDto;
import com.petsalud.backendpetsalud.dto.response.UsuarioDto;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private UsuarioDto translateUserDto(Usuario usuario) {
        List<Mascota> mascotas = usuario.getMascotas();
        List<MascotaDto> mascotasDto = mascotas
                .stream()
                .map(mascota -> new MascotaDto(
                        mascota.getId(),
                        mascota.getNombre(),
                        mascota.getEspecie(),
                        mascota.getRaza(),
                        mascota.getFechaNacimiento(),
                        mascota.getSexo(),
                        usuario.getId()
                ))
                .toList();
        return new UsuarioDto(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getTelefono(),
                usuario.getDireccion(),
                mascotasDto
        );
    }

    @Override
    @Transactional
    public Usuario registrarUsuario(Usuario usuario) {
        // Verificar si faltan datos
        if ( usuario.getEmail() == null
                || usuario.getNombre() == null
                || usuario.getRol() == null
        ) {
            throw new IllegalArgumentException("Uno o mas argumentos incorrectos");
        }
        // Verificar si el email ya está registrado
        Optional<Usuario> usuarioExistente = usuarioRepository.findByEmail(usuario.getEmail());
        if (usuarioExistente.isPresent()) {
            throw new IllegalArgumentException("El email ya está registrado");
        }
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioDto> obtenerUsuarioPorId(Long id) {
        Optional<Usuario> user =  usuarioRepository.findById(id);
        if (user.isPresent()) {
            Usuario usuario = user.get();
            return Optional.of(translateUserDto(usuario));
        } else {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioDto> obtenerUsuarioPorEmail(String email) {
        Optional<Usuario> user =  usuarioRepository.findByEmail(email);
        if (user.isPresent()) {
            Usuario usuario = user.get();
            return Optional.of(translateUserDto(usuario));
        } else {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public UsuarioDto actualizarUsuario(Long id, Usuario usuarioActualizado) {
        return usuarioRepository.findById(id).map(usuario -> {
            usuario.setNombre(usuarioActualizado.getNombre());
            usuario.setApellido(usuarioActualizado.getApellido());
            usuario.setTelefono(usuarioActualizado.getTelefono());
            usuario.setDireccion(usuarioActualizado.getDireccion());
            // No actualizar email ni password aquí por seguridad
            Usuario modifiedUser = usuarioRepository.save(usuario);
            return translateUserDto(modifiedUser);
        }).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    @Override
    @Transactional
    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDto> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::translateUserDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkForPet(String username, Long idMascota){
        boolean exists = false;
        Optional<Usuario> user = usuarioRepository.findByEmail(username);
        if (user.isPresent()) {
            for (Mascota pet : user.get().getMascotas()) {
              if (pet.getId().equals(idMascota)) {
                  exists = true;
                  break;
              }
            }
            return exists;
        } else {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
    }
}
