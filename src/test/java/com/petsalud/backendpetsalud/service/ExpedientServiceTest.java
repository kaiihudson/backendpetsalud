package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.VeterinarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.fail;

@ExtendWith(MockitoExtension.class)
public class ExpedientServiceTest {

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private VeterinarioRepository veterinarioRepository;

    ExpedienteMedicoServiceImpl expedienteMedicoService;


    private static final ZoneId ZONE = ZoneId.of("America/Santiago");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 6, 6, 13, 0);
    private static final Clock FIXED_CLOCK = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);

    @BeforeEach
    void setUp() {
        expedienteMedicoService = new ExpedienteMedicoServiceImpl(
                expedienteMedicoRepository,
                mascotaRepository,
                veterinarioRepository,
                FIXED_CLOCK
        );
    }

    @Test
    void agregarRegistro_allValid(){
        Long mascotaId = 1L;
        Long veterinarioId = 2L;
        new Usuario();
        Usuario usuario = Usuario.builder()
                .id(1L)
                .email("someEmail")
                .password("someEncodedPassword")
                .nombre("someNombre")
                .apellido("someApellido")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.CLIENTE)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .nombre("someNombre")
                .especie("someEspecie")
                .raza("someRaza")
                .fechaNacimiento(LocalDate.from(NOW.minusDays(283)))
                .sexo("someSexo")
                .propietario(usuario)
                .citas(new ArrayList<>())
                .expedientesMedicos(new ArrayList<>())
                .build();
        new Veterinario();
        Veterinario vet = Veterinario.builder()
                .inicioTurno(LocalTime.NOON)
                .finTurno(LocalTime.MIDNIGHT)
                .id(2L)
                .email("someEmailnew")
                .password("someotherPassword")
                .nombre("someOtherName")
                .apellido("someOtherLastName")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.VETERINARIO)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new ExpedienteMedico();
        ExpedienteMedico record = ExpedienteMedico.builder()
                .id(1L)
                .fecha(NOW)
                .descripcion("someDescripcion")
                .diagnostico("someDiagnostic")
                .tratamiento("someTratamiento")
                .mascota(mascota)
                .veterinario(vet)
                .build();
        when(mascotaRepository.findById(mascotaId)).thenReturn(Optional.of(mascota));
        when(veterinarioRepository.findById(veterinarioId)).thenReturn(Optional.of(vet));
        when(expedienteMedicoRepository.save(record)).thenReturn(record);

        ExpedienteMedico exp =  expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, record);
        assertEquals(exp.getId().longValue(), 1L);
        assertEquals(vet, exp.getVeterinario());
    }

    @Test
    void agregarRegistro_mascotaInvalid_failure(){
        Long mascotaId = 1L;
        Long veterinarioId = 2L;
        new Veterinario();
        Veterinario vet = Veterinario.builder()
                .inicioTurno(LocalTime.NOON)
                .finTurno(LocalTime.MIDNIGHT)
                .id(2L)
                .email("someEmailnew")
                .password("someotherPassword")
                .nombre("someOtherName")
                .apellido("someOtherLastName")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.VETERINARIO)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new ExpedienteMedico();
        ExpedienteMedico record = ExpedienteMedico.builder()
                .id(1L)
                .fecha(NOW)
                .descripcion("someDescripcion")
                .diagnostico("someDiagnostic")
                .tratamiento("someTratamiento")
                .mascota(new Mascota())
                .veterinario(vet)
                .build();
        when(mascotaRepository.findById(mascotaId)).thenReturn(Optional.empty());

        try {expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, record);
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals(e.getMessage(), "Mascota no encontrada");
        }
    }

    @Test
    void agregarRegistro_veterinarioInvalid_failure(){
        Long mascotaId = 1L;
        Long veterinarioId = 2L;
        new Usuario();
        Usuario usuario = Usuario.builder()
                .id(1L)
                .email("someEmail")
                .password("someEncodedPassword")
                .nombre("someNombre")
                .apellido("someApellido")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.CLIENTE)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .nombre("someNombre")
                .especie("someEspecie")
                .raza("someRaza")
                .fechaNacimiento(LocalDate.from(NOW.minusDays(283)))
                .sexo("someSexo")
                .propietario(usuario)
                .citas(new ArrayList<>())
                .expedientesMedicos(new ArrayList<>())
                .build();
        new Veterinario();
        Veterinario vet = Veterinario.builder()
                .inicioTurno(LocalTime.NOON)
                .finTurno(LocalTime.MIDNIGHT)
                .id(2L)
                .email("someEmailnew")
                .password("someotherPassword")
                .nombre("someOtherName")
                .apellido("someOtherLastName")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.VETERINARIO)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new ExpedienteMedico();
        ExpedienteMedico record = ExpedienteMedico.builder()
                .id(1L)
                .fecha(NOW)
                .descripcion("someDescripcion")
                .diagnostico("someDiagnostic")
                .tratamiento("someTratamiento")
                .mascota(mascota)
                .veterinario(vet)
                .build();
        when(mascotaRepository.findById(mascotaId)).thenReturn(Optional.of(mascota));
        when(veterinarioRepository.findById(veterinarioId)).thenReturn(Optional.empty());

        try {
            expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, record);
            fail();
        } catch (IllegalArgumentException e) {
            assertEquals(e.getMessage(), "Veterinario no encontrado");
        }
    }

    @Test
    void getRegistro_allValid(){
        Long idRegistro = 1L;
        Usuario usuario = Usuario.builder()
                .id(1L)
                .email("someEmail")
                .password("someEncodedPassword")
                .nombre("someNombre")
                .apellido("someApellido")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.CLIENTE)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .nombre("someNombre")
                .especie("someEspecie")
                .raza("someRaza")
                .fechaNacimiento(LocalDate.from(NOW.minusDays(283)))
                .sexo("someSexo")
                .propietario(usuario)
                .citas(new ArrayList<>())
                .expedientesMedicos(new ArrayList<>())
                .build();
        new Veterinario();
        Veterinario vet = Veterinario.builder()
                .inicioTurno(LocalTime.NOON)
                .finTurno(LocalTime.MIDNIGHT)
                .id(2L)
                .email("someEmailnew")
                .password("someotherPassword")
                .nombre("someOtherName")
                .apellido("someOtherLastName")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.VETERINARIO)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new ExpedienteMedico();
        ExpedienteMedico record = ExpedienteMedico.builder()
                .id(1L)
                .fecha(NOW)
                .descripcion("someDescripcion")
                .diagnostico("someDiagnostic")
                .tratamiento("someTratamiento")
                .mascota(mascota)
                .veterinario(vet)
                .build();
        when(expedienteMedicoRepository.findById(1L)).thenReturn(Optional.of(record));
        expedienteMedicoService.obtenerRegistroPorId(idRegistro);
    }

    @Test
    void getRegistro_invalidID_failure(){
        Long idRegistro = 1L;
        when(expedienteMedicoRepository.findById(1L)).thenReturn(Optional.empty());
        expedienteMedicoService.obtenerRegistroPorId(idRegistro);
        assertEquals(expedienteMedicoRepository.findById(1L), Optional.empty());
    }

    @Test
    void getMascotaRegistros_allValid(){

        Long mascotaId = 1L;
        new Usuario();
        Usuario usuario = Usuario.builder()
                .id(1L)
                .email("someEmail")
                .password("someEncodedPassword")
                .nombre("someNombre")
                .apellido("someApellido")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.CLIENTE)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .nombre("someNombre")
                .especie("someEspecie")
                .raza("someRaza")
                .fechaNacimiento(LocalDate.from(NOW.minusDays(283)))
                .sexo("someSexo")
                .propietario(usuario)
                .citas(new ArrayList<>())
                .expedientesMedicos(new ArrayList<>())
                .build();
        new Veterinario();
        Veterinario vet = Veterinario.builder()
                .inicioTurno(LocalTime.NOON)
                .finTurno(LocalTime.MIDNIGHT)
                .id(2L)
                .email("someEmailnew")
                .password("someotherPassword")
                .nombre("someOtherName")
                .apellido("someOtherLastName")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.VETERINARIO)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new ExpedienteMedico();
        ExpedienteMedico record = ExpedienteMedico.builder()
                .id(1L)
                .fecha(NOW)
                .descripcion("someDescripcion")
                .diagnostico("someDiagnostic")
                .tratamiento("someTratamiento")
                .mascota(mascota)
                .veterinario(vet)
                .build();
        when(expedienteMedicoRepository .findByMascotaId(mascotaId)).thenReturn(List.of(record));

        List<ExpedienteMedico> exp = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        assertEquals(exp.size(), 1);
    }

    @Test
    void getMascotaRegistros_mascotaInvalid_failure(){
        Long mascotaId = 1L;
        new Usuario();
        Usuario usuario = Usuario.builder()
                .id(1L)
                .email("someEmail")
                .password("someEncodedPassword")
                .nombre("someNombre")
                .apellido("someApellido")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.CLIENTE)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new Mascota();
        Mascota mascota = Mascota.builder()
                .id(1L)
                .nombre("someNombre")
                .especie("someEspecie")
                .raza("someRaza")
                .fechaNacimiento(LocalDate.from(NOW.minusDays(283)))
                .sexo("someSexo")
                .propietario(usuario)
                .citas(new ArrayList<>())
                .expedientesMedicos(new ArrayList<>())
                .build();
        new Veterinario();
        Veterinario vet = Veterinario.builder()
                .inicioTurno(LocalTime.NOON)
                .finTurno(LocalTime.MIDNIGHT)
                .id(2L)
                .email("someEmailnew")
                .password("someotherPassword")
                .nombre("someOtherName")
                .apellido("someOtherLastName")
                .telefono("someTelefono")
                .direccion("someDireccion")
                .rol(Rol.VETERINARIO)
                .mascotas(new ArrayList<>())
                .ventas(new ArrayList<>())
                .recompensas(new ArrayList<>())
                .notificaciones(new ArrayList<>())
                .build();
        new ExpedienteMedico();
        ExpedienteMedico record = ExpedienteMedico.builder()
                .id(1L)
                .fecha(NOW)
                .descripcion("someDescripcion")
                .diagnostico("someDiagnostic")
                .tratamiento("someTratamiento")
                .mascota(mascota)
                .veterinario(vet)
                .build();
        when(expedienteMedicoRepository .findByMascotaId(mascotaId)).thenReturn(List.of(record));

        List<ExpedienteMedico> exp = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        assertEquals(exp.size(), 1);
    }

    @Test
    void deleteRegistro(){
        expedienteMedicoService.eliminarRegistro(1L);
        verify(expedienteMedicoRepository, times(1)).deleteById(1L);
    }
}
