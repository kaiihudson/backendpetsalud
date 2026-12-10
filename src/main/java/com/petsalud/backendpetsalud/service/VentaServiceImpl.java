package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.response.MascotaDto;
import com.petsalud.backendpetsalud.dto.response.ProductoDto;
import com.petsalud.backendpetsalud.dto.response.UsuarioDto;
import com.petsalud.backendpetsalud.dto.response.VentaDto;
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

    private VentaDto translateVentaDto(Venta venta){
        Usuario usuario = venta.getUsuario();
        List<Mascota> mascotas = venta.getUsuario().getMascotas();
        List<MascotaDto>  mascotasDto = mascotas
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
        List<Producto> productos = venta.getProductos();
        List<ProductoDto> productosDto = productos
                .stream()
                .map(producto -> new ProductoDto(
                        producto.getId(),
                        producto.getNombre(),
                        producto.getDescripcion(),
                        producto.getPrecio(),
                        producto.getStock(),
                        producto.getCategoria().toString(),
                        producto.getProveedor() != null ? producto.getProveedor().getId() : null
                ))
                .toList();
        return new VentaDto(
                venta.getId(),
                venta.getFecha(),
                venta.getTotal(),
                new UsuarioDto(
                        usuario.getId(),
                        usuario.getEmail(),
                        usuario.getNombre(),
                        usuario.getApellido(),
                        usuario.getTelefono(),
                        usuario.getDireccion(),
                        mascotasDto
                ),
                productosDto
        );
    }

    @Override
    @Transactional
    public VentaDto realizarVenta(Long usuarioId, List<Long> productosIds) {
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
        return translateVentaDto(ventaRealizada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VentaDto> obtenerVentaPorId(Long id) {
        Optional<Venta> venta = ventaRepository.findById(id);
        if (venta.isPresent()) {
            Venta ventaFinal = venta.get();
            return Optional.of(translateVentaDto(ventaFinal));
        } else {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDto> listarVentasPorUsuario(Long usuarioId) {
        List<Venta> ventas = ventaRepository.findByUsuarioId(usuarioId);
        return ventas
                .stream()
                .map(this::translateVentaDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaDto> listarTodasLasVentas() {
        return ventaRepository.findAll()
                .stream()
                .map(this::translateVentaDto)
                .toList();
    }
}

