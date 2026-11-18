package udh.edu.vecired.Models;

public class CategoriasAdapter {

    public static String[] obtenerCategorias() {
        return new String[]{
                "Seleccionar categoría",
                "Vehículos y transporte",
                "Herramientas",
                "Hogar y muebles",
                "Tecnología",
                "Ropa y accesorios",
                "Educación",
                "Deportes",
                "Jardinería",
                "Cocina",
                "Electrodomésticos",
                "Entretenimiento",
                "Servicios",
                "Otros"
        };
    }

    public static String[] obtenerCategoriasFiltro() {
        String[] categorias = obtenerCategorias();
        categorias[0] = "Todas las categorías";
        return categorias;
    }
}
