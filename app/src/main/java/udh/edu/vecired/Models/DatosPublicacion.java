package udh.edu.vecired.Models;

import java.util.ArrayList;
import java.util.List;

public class DatosPublicacion {

    public static List<Publicacion> ObtenerPublicaciones(){
        List<Publicacion> lista = new ArrayList<>();

        lista.add(new Publicacion(
                1,
                "Taladro eléctrico",
                "Presto mi taladro para trabajos domésticos.",
                "Herramientas",
                "Disponible",
                "Zona Centro",
                "Carlos"
        ));

        lista.add(new Publicacion(
                2,
                "Bicicleta montañera",
                "Bicicleta disponible para préstamo.",
                "Deportes",
                "Disponible",
                "Zona Norte",
                "María"
        ));

        lista.add(new Publicacion(
                3,
                "Servicio de jardinería",
                "Ofrezco ayuda para cuidar jardines y plantas.",
                "Servicios",
                "Disponible",
                "Zona Sur",
                "José"
        ));

        lista.add(new Publicacion(
                4,
                "Escalera de aluminio",
                "Escalera de varios niveles para trabajos en casa.",
                "Hogar",
                "Prestado",
                "Zona Este",
                "Lucía"
        ));

        lista.add(new Publicacion(
                5,
                "Máquina de coser",
                "Disponible para compartir con vecinos.",
                "Electrodomésticos",
                "Disponible",
                "Zona Oeste",
                "Andrea"
        ));

        return lista;
    }
}
