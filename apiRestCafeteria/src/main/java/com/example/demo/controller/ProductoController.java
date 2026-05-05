package com.example.demo.controller;

import com.example.demo.dto.ProductoUpdateDTO;
import com.example.demo.entity.Categoria;
import com.example.demo.entity.Producto;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin("*")
public class ProductoController {

    private static final String UPLOAD_DIR = "/var/www/comandasleadto/uploads";
    private static final String BASE_URL = "https://comandasleadto.duckdns.org/uploads/";
    private final CategoriaRepository categoriaRepository;

    @Autowired
    public ProductoController(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }
    private final ProductoRepository productoRepository;

  

    private void eliminarImagenAnterior(String urlImagen) {
        if (urlImagen != null && !urlImagen.isEmpty()) {
            try {
                String filename = urlImagen.substring(urlImagen.lastIndexOf("/") + 1);
                Path filePath = Paths.get(UPLOAD_DIR).resolve(filename);
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("⚠ No se pudo eliminar la imagen: " + urlImagen);
            }
        }
    }

    @GetMapping
    public List<Producto> getAll() {
        return productoRepository.findAll();
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<Producto> getById(@PathVariable String codigo) {
        return productoRepository.findById(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Producto create(@RequestBody Producto producto) {
        // Si no viene el campo activo, lo ponemos en true
        if (producto.getActivo() == null) {
            producto.setActivo(true);
        }
        return productoRepository.save(producto);
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Archivo vacío"));
        }
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String originalFilename = file.getOriginalFilename();
            String filename = System.currentTimeMillis() + "_" + originalFilename;
            Path filepath = uploadPath.resolve(filename);

            Files.copy(file.getInputStream(), filepath, StandardCopyOption.REPLACE_EXISTING);

            String urlImagen = BASE_URL + filename;

            return ResponseEntity.ok(Map.of("url", urlImagen));
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al guardar la imagen"));
        }
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<Producto> update(
            @PathVariable String codigo,
            @RequestBody ProductoUpdateDTO dto) {

        Producto producto = productoRepository.findById(codigo)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        if (dto.getNombreProducto() != null)
            producto.setNombreProducto(dto.getNombreProducto());

        if (dto.getProveedor() != null)
            producto.setProveedor(dto.getProveedor());

        if (dto.getDescripcion() != null)
            producto.setDescripcion(dto.getDescripcion());

        if (dto.getPrecioCompra() != null)
            producto.setPrecioCompra(dto.getPrecioCompra().floatValue()); // 🔥 CONVERSIÓN

        if (dto.getPrecioVenta() != null)
            producto.setPrecioVenta(dto.getPrecioVenta().floatValue()); // 🔥 CONVERSIÓN

        if (dto.getCantidadExistente() != null)
            producto.setCantidadExistente(dto.getCantidadExistente().floatValue()); // 🔥 CONVERSIÓN

        if (dto.getActivo() != null)
            producto.setActivo(dto.getActivo());

        if (dto.getImg() != null && !dto.getImg().isEmpty()) {
            eliminarImagenAnterior(producto.getImg());
            producto.setImg(dto.getImg());
        }

        if (dto.getCaducidad() != null)
            producto.setCaducidad(dto.getCaducidad().toString()); // LocalDate → String

        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            producto.setCategoria(categoria);
        }

        return ResponseEntity.ok(productoRepository.save(producto));
    }


    @DeleteMapping("/{codigo}")
    public ResponseEntity<?> delete(@PathVariable String codigo) {
        return productoRepository.findById(codigo).map(producto -> {
            eliminarImagenAnterior(producto.getImg());
            productoRepository.delete(producto);
            return ResponseEntity.noContent().build();
        }).orElse(ResponseEntity.notFound().build());
    }
    
    
}
