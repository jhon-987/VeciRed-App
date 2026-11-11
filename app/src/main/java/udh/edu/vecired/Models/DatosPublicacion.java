package udh.edu.vecired.Models;

import java.util.ArrayList;
import java.util.List;

public class DatosPublicacion {

    private static final List<Publicacion> listaPublicaciones =
            new ArrayList<>();

    static {
        cargarDatosIniciales();
    }

    private static void cargarDatosIniciales() {

        listaPublicaciones.add(new Publicacion(
                1,
                "Taladro eléctrico",
                "Presto mi taladro para trabajos domésticos.",
                "Herramientas",
                "Disponible",
                "Zona Centro",
                "Carlos"
        ));

        listaPublicaciones.add(new Publicacion(
                2,
                "Bicicleta montañera",
                "Bicicleta disponible para préstamo.",
                "Deportes",
                "Disponible",
                "Zona Norte",
                "María"
        ));

        listaPublicaciones.add(new Publicacion(
                3,
                "Servicio de jardinería",
                "Ofrezco ayuda para cuidar jardines y plantas.",
                "Servicios",
                "Disponible",
                "Zona Sur",
                "José"
        ));

        listaPublicaciones.add(new Publicacion(
                4,
                "Escalera de aluminio",
                "Escalera de varios niveles para trabajos en casa.",
                "Hogar",
                "Prestado",
                "Zona Este",
                "Lucía"
        ));

        listaPublicaciones.add(new Publicacion(
                5,
                "Máquina de coser",
                "Disponible para compartir con vecinos.",
                "Electrodomésticos",
                "Disponible",
                "Zona Oeste",
                "Andrea"
        ));
    }
        public static List<Publicacion> obtenerPublicaciones () {
            return listaPublicaciones;
        }

        public static void agregarPublicacion (Publicacion publicacion){
            listaPublicaciones.add(0, publicacion);
        }

        public static int obtenerNuevoId () {
            return listaPublicaciones.size() + 1;
        }
}
