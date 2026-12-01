package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.MascotaDTO;
import com.petsalud.backendpetsalud.dto.ProductoDTO;
import com.petsalud.backendpetsalud.dto.UsuarioDTO;
import com.petsalud.backendpetsalud.dto.VentaDTO;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;

    private final UsuarioRepository usuarioRepository;

    private final ProductoRepository productoRepository;

    private final Clock clock;

    public VentaServiceImpl(VentaRepository ventaRepository, UsuarioRepository usuarioRepository, ProductoRepository productoRepository, Clock clock) {
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
        this.clock = clock;
    }

    private VentaDTO translateVentaDTO(Venta venta){
        Usuario usuario = venta.getUsuario();
        List<Mascota> mascotas = venta.getUsuario().getMascotas();
        List<MascotaDTO>  mascotasDTO = mascotas
                .stream()
                .map(mascota -> new MascotaDTO(
                        mascota.getId(),
                        mascota.getNombre(),
                        mascota.getEspecie(),
                        mascota.getRaza(),
                        mascota.getSexo()
                ))
                .toList();
        List<Producto> productos = venta.getProductos();
        List<ProductoDTO> productoDTOS = productos
                .stream()
                .map(producto -> new ProductoDTO(
                        producto.getId(),
                        producto.getNombre(),
                        producto.getDescripcion(),
                        producto.getPrecio(),
                        producto.getStock(),
                        producto.getCategoria().toString()
                ))
                .toList();
        return new VentaDTO(
                venta.getId(),
                venta.getFecha(),
                venta.getTotal(),
                new UsuarioDTO(
                        usuario.getId(),
                        usuario.getEmail(),
                        usuario.getNombre(),
                        usuario.getApellido(),
                        usuario.getTelefono(),
                        usuario.getDireccion(),
                        mascotasDTO
                ),
                productoDTOS
        );
    }

    @Override
    @Transactional
    public VentaDTO realizarVenta(Long usuarioId, List<Long> productosIds) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        List<Producto> productos = productoRepository.findAllById(productosIds);

        if (productos.size() != productosIds.size()) {
            throw new IllegalArgumentException("Algunos productos no fueron encontrados");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Producto producto : productos) {
            if (producto.getStock() <= 0) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no tiene stock disponible");
            }
            // Restar stock
            producto.setStock(producto.getStock() - 1);
            productoRepository.save(producto);

            total = total.add(producto.getPrecio());
        }

        Venta venta = Venta.builder()
                .usuario(usuario)
                .productos(productos)
                .total(total)
                .fecha(LocalDateTime.now(clock))
                .build();

        Venta ventaRealizada = ventaRepository.save(venta);
        return translateVentaDTO(ventaRealizada);
    }

    @Override
    public Optional<VentaDTO> obtenerVentaPorId(Long id) {
        Optional<Venta> venta = ventaRepository.findById(id);
        if (venta.isPresent()) {
            Venta ventaFinal = venta.get();
            return Optional.of(translateVentaDTO(ventaFinal));
        } else {
            return Optional.empty();
        }
    }

    @Override
    public List<VentaDTO> listarVentasPorUsuario(Long usuarioId) {
        List<Venta> ventas = ventaRepository.findByUsuarioId(usuarioId);
        return ventas
                .stream()
                .map(this::translateVentaDTO)
                .toList();
    }

    @Override
    public List<VentaDTO> listarTodasLasVentas() {
        return ventaRepository.findAll()
                .stream()
                .map(this::translateVentaDTO)
                .toList();
    }
}

