package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Veterinario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.VeterinarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ExpedienteMedicoServiceImpl implements ExpedienteMedicoService {

    private final ExpedienteMedicoRepository expedienteMedicoRepository;

    private final MascotaRepository mascotaRepository;

    private final Clock clock;

    private final VeterinarioRepository veterinarioRepository;

    public ExpedienteMedicoServiceImpl(ExpedienteMedicoRepository expedienteMedicoRepository, MascotaRepository mascotaRepository, VeterinarioRepository veterinarioRepository, Clock clock) {
        this.expedienteMedicoRepository = expedienteMedicoRepository;
        this.mascotaRepository = mascotaRepository;
        this.veterinarioRepository = veterinarioRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ExpedienteMedico agregarRegistro(Long mascotaId, Long veterinarioId, ExpedienteMedico registro) {
        Mascota mascota = mascotaRepository.findById(mascotaId)
                .orElseThrow(() -> new IllegalArgumentException("Mascota no encontrada"));

        Veterinario veterinario = veterinarioRepository.findById(veterinarioId)
                .orElseThrow(() -> new IllegalArgumentException("Veterinario no encontrado"));

        registro.setMascota(mascota);
        registro.setVeterinario(veterinario);
        registro.setFecha(LocalDateTime.now(clock));

        return expedienteMedicoRepository.save(registro);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExpedienteMedico> obtenerRegistroPorId(Long id) {
        return expedienteMedicoRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpedienteMedico> listarRegistrosPorMascota(Long mascotaId) {
        return expedienteMedicoRepository.findByMascotaId(mascotaId);
    }

    @Override
    @Transactional
    public void eliminarRegistro(Long id) {
        expedienteMedicoRepository.deleteById(id);
    }
}
