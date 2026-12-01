package com.museodelosmuseos.productos.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.museodelosmuseos.productos.model.ProductoModel;
import com.museodelosmuseos.productos.repository.ProductoRepository;

/** Carga los 10 productos iniciales al arrancar ms-productos. Solo agrega lo que falta, nunca duplica. */
@Component
public class DataLoader implements CommandLineRunner {

    private final ProductoRepository productos;

    public DataLoader(ProductoRepository productos) {
        this.productos = productos;
    }

    @Override
    public void run(String... args) {
        List<ProductoModel> lista = List.of(
                new ProductoModel("C001", "Curso de Curaduría Virtual", "Aprende a diseñar y montar exposiciones en línea, paso a paso.", 49.0, null, "Curso", 999),
                new ProductoModel("C002", "Curso Museos y Comunidad", "Estrategias para acercar los museos a su comunidad.", 39.0, null, "Curso", 999),
                new ProductoModel("C003", "Curso de Restauración Virtual", "Técnicas digitales para documentar y restaurar piezas patrimoniales.", 55.0, null, "Curso", 999),
                new ProductoModel("C004", "Taller de Arte Digital", "Taller práctico de ilustración y modelado de obras en 3D.", 29.0, null, "Curso", 999),
                new ProductoModel("L001", "Historia del Arte Iberoamericano", "Recorrido ilustrado por el arte de la región, desde lo precolombino a lo contemporáneo.", 35.0, null, "Libro", 12),
                new ProductoModel("L002", "Libro de Conservación Preventiva", "Manual para cuidar colecciones: luz, humedad, temperatura y almacenaje.", 42.0, null, "Libro", 8),
                new ProductoModel("L003", "Guía de Museos de Chile", "Guía con los principales museos de Chile, sus colecciones y horarios.", 22.5, null, "Libro", 20),
                new ProductoModel("M001", "Kit de Conservación de Documentos", "Guantes, cajas libres de ácido y papel de archivo para proteger documentos.", 120.0, null, "Material", 5),
                new ProductoModel("M002", "Réplica de Cerámica Precolombina", "Réplica artesanal de una vasija precolombina, hecha a mano.", 68.0, null, "Material", 3),
                new ProductoModel("M003", "Taza Conmemorativa", "Taza de cerámica con ilustraciones de piezas patrimoniales.", 12.0, null, "Material", 0));

        for (ProductoModel p : lista) {
            if (!productos.existsById(p.getId())) {
                productos.save(p);
            }
        }
    }
}
