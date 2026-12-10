package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.UsuarioDto;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    // create a user with minimal info
    @Test
    public void createUser_withMinimalInfo(){
        Usuario user = Usuario
                .builder()
                .email("testEmail")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(user);

        Usuario saved = usuarioService.registrarUsuario(user);

        assertNotNull(saved);
        verify(usuarioRepository, times(1)).save(user);
        verify(usuarioRepository, times(1)).findByEmail("testEmail");
    }
    @Test
    public void createUser_withoutMinimalInfo(){
        Usuario user = Usuario.builder()
                .email("a")
                .password("b")
                .build();
        try {
            usuarioService.registrarUsuario(user);
            fail();
        } catch (Exception e) {
            assertEquals("Uno o mas argumentos incorrectos", e.getMessage());
        }

    }
    // try to create a user that already exists
    @Test
    public void createUser_withAnAlreadyExistentUser(){
        Usuario user = Usuario
                .builder()
                .email("testEmail")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        Usuario cloneUser = Usuario
                .builder()
                .email("testEmail")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        when(usuarioRepository.findByEmail("testEmail")).thenReturn(Optional.of(user));
        try {
            usuarioService.registrarUsuario(cloneUser);
            fail("no encontro el usuario");
        } catch (IllegalArgumentException e) {
            assertEquals("El email ya está registrado", e.getMessage());
        }
    }
    // get a usuario, given its id
    @Test
    public void getUser_withID(){
        Usuario user = Usuario
                .builder()
                .id(1L)
                .email("testEmail")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        when(usuarioRepository.findById(any())).thenReturn(Optional.of(user));
        Optional<UsuarioDto> responseUser = usuarioService.obtenerUsuarioPorId(1L);
        assertNotNull(responseUser);
        responseUser.ifPresent( lambdaUser -> {
            assertEquals(lambdaUser.id(), user.getId());
            assertEquals(lambdaUser.email(), user.getEmail());
            assertEquals(lambdaUser.nombre(), user.getNombre());
            assertEquals(lambdaUser.apellido(), user.getApellido());
            assertEquals(lambdaUser.direccion(), user.getDireccion());
        });
    }
    // get a usuario, given its id, find no user
    @Test
    public void getUser_withID_findNothing(){
        when(usuarioRepository.findById(any())).thenReturn(Optional.empty());
        Optional<UsuarioDto> responseUser = usuarioService.obtenerUsuarioPorId(1L);
        assertNotNull(responseUser);
    }
    // get a usuario, given its email
    @Test
    public void getUser_withEmail(){
        Usuario user = Usuario
                .builder()
                .id(1L)
                .email("testEmail")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        when(usuarioRepository.findByEmail(any())).thenReturn(Optional.of(user));
        Optional<UsuarioDto> responseUser = usuarioService.obtenerUsuarioPorEmail("testEmail");
        assertNotNull(responseUser);
        responseUser.ifPresent( lambdaUser -> {
            assertEquals(lambdaUser.id(), user.getId());
            assertEquals(lambdaUser.email(), user.getEmail());
            assertEquals(lambdaUser.nombre(), user.getNombre());
            assertEquals(lambdaUser.apellido(), user.getApellido());
            assertEquals(lambdaUser.direccion(), user.getDireccion());
        });
    }
    // get a usuario, given its email, find no user
    @Test
    public void getUser_withEmail_findNothing(){
        when(usuarioRepository.findByEmail(any())).thenReturn(Optional.empty());
        Optional<UsuarioDto> responseUser = usuarioService.obtenerUsuarioPorEmail("testEmail");
        assertNotNull(responseUser);
    }
    // modify a usuario, with a new usuario
    @Test
    public void modifyUser_withNewUser(){
        Usuario user = Usuario
                .builder()
                .id(1L)
                .email("testEmail")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        Usuario newUser = Usuario
                .builder()
                .id(1L)
                .email("testEmail")
                .password("password")
                .nombre("newName")
                .apellido("newApellido")
                .direccion("newDireccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .telefono("123456789")
                .build();
        when(usuarioRepository.findById(any())).thenReturn(Optional.of(user));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(newUser);
        UsuarioDto responseUser = usuarioService.actualizarUsuario(1L, newUser);
        assertNotNull(responseUser);
        assertEquals(responseUser.id(), newUser.getId());
        assertEquals(responseUser.email(), newUser.getEmail());
        assertEquals(responseUser.nombre(), newUser.getNombre());
        assertEquals(responseUser.apellido(), newUser.getApellido());
        assertEquals(responseUser.direccion(), newUser.getDireccion());
        assertEquals(responseUser.telefono(), newUser.getTelefono());
    }
    // modify a usuario, when usuario is invalid
    @Test
    public void modifyUser_withNewUser_whenOGUserIsInvalid(){

        Usuario newUser = Usuario
                .builder()
                .id(1L)
                .email("testEmail")
                .password("password")
                .nombre("newName")
                .apellido("newApellido")
                .direccion("newDireccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .telefono("123456789")
                .build();
        when(usuarioRepository.findById(any())).thenReturn(Optional.empty());
        try {
            usuarioService.actualizarUsuario(1L, newUser);
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Usuario no encontrado", e.getMessage());
        }
    }
    // delete a user with invalid id
    @Test
    public void deleteUser(){
        Long id = 1L;
        usuarioService.eliminarUsuario(id);
        verify(usuarioRepository, times(1)).deleteById(id);
    }
    // list multiple users
    @Test
    public void listUsers(){
        Usuario user1 = Usuario
                .builder()
                .id(1L)
                .email("testEmail")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        Usuario user2 = Usuario
                .builder()
                .id(2L)
                .email("testEmail2")
                .password("password")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        when(usuarioRepository.findAll()).thenReturn(Arrays.asList(user1, user2));
        List<UsuarioDto> usuarios = usuarioService.listarUsuarios();
        assertEquals(2, usuarios.size());
    }
    @Test
    public void checkIfUserHasPet_petExists(){
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .build();
        new Usuario();
        Usuario user = Usuario.builder()
                .id(1L)
                .email("someUsuario")
                .mascotas(Collections.singletonList(mascota))
                .build();
        String username = "someUsuario";
        Long mascotaId = 1L;
        when(usuarioRepository.findByEmail(any())).thenReturn(Optional.of(user));
        boolean check = usuarioService.checkForPet(username, mascotaId);
        assertTrue(check);
    }
    @Test
    public void checkIfUserHasPet_petDoesNotExist(){
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(2L)
                .build();
        new Usuario();
        Usuario user = Usuario.builder()
                .id(1L)
                .email("someUsuario")
                .mascotas(Collections.singletonList(mascota))
                .build();
        String username = "someUsuario";
        Long mascotaId = 1L;
        when(usuarioRepository.findByEmail(any())).thenReturn(Optional.of(user));
        boolean check = usuarioService.checkForPet(username, mascotaId);
        assertFalse(check);
    }
    @Test
    public void checkIfUserHasPet_userDoesNotExist(){
        String username = "someUsuario";
        Long mascotaId = 1L;
        when(usuarioRepository.findByEmail(username)).thenReturn(Optional.empty());
        try {
            usuarioService.checkForPet(username, mascotaId);
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Usuario no encontrado", e.getMessage());
        }

    }
    @Test
    public void checkIfUserHasPet_userHasNoPets(){
        String username = "someUsuario";
        Long mascotaId = 1L;
        new Usuario();
        Usuario user = Usuario.builder()
                .id(1L)
                .email(username)
                .mascotas(new ArrayList<>())
                .build();
        when(usuarioRepository.findByEmail(username)).thenReturn(Optional.of(user));
        boolean check = usuarioService.checkForPet(username, mascotaId);
        assertFalse(check);
    }
    @Test
    public void modifyUser_doesNotUpdateEmailNorPassword(){
        Usuario user = Usuario.builder()
                .id(1L)
                .email("oldEmail")
                .password("oldHash")
                .nombre("name")
                .apellido("apellido")
                .direccion("direccion")
                .mascotas(new ArrayList<>())
                .rol(Rol.CLIENTE)
                .build();
        Usuario update = Usuario.builder()
                .email("newEmail")
                .password("newHash")
                .nombre("newName")
                .apellido("newApellido")
                .telefono("999")
                .direccion("newDireccion")
                .rol(Rol.ADMIN)
                .build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(user));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        usuarioService.actualizarUsuario(1L, update);

        assertEquals("oldEmail", user.getEmail());
        assertEquals("oldHash", user.getPassword());
        assertEquals("newName", user.getNombre());
        assertEquals(Rol.CLIENTE, user.getRol());
    }
    @Test
    public void listUsers_emptyList(){
        when(usuarioRepository.findAll()).thenReturn(List.of());
        List<UsuarioDto> usuarios = usuarioService.listarUsuarios();
        assertTrue(usuarios.isEmpty());
    }
    @Test
    public void createUser_nullNombre_throws() {
        Usuario user = Usuario.builder()
                .email("a")
                .password("b")
                .nombre(null)
                .rol(Rol.CLIENTE)
                .build();
        try {
            usuarioService.registrarUsuario(user);
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals("Uno o mas argumentos incorrectos", e.getMessage());
        }
        verify(usuarioRepository, never()).save(any());
    }
}
