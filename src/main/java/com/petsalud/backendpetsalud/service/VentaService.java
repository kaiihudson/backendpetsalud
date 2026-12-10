package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.VentaDto;

import java.util.List;
import java.util.Optional;

public interface VentaService {
    VentaDto realizarVenta(Long usuarioId, List<Long> productosIds);
    Optional<VentaDto> obtenerVentaPorId(Long id);
    List<VentaDto> listarVentasPorUsuario(Long usuarioId);
    List<VentaDto> listarTodasLasVentas();
}
