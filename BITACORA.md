# BITÁCORA DE DESARROLLO – VECIRED

**Proyecto:** VeciRed – Aplicación móvil vecinal  
**Paquete:** `udh.edu.vecired`  
**Repositorio:** https://github.com/jhon-987/VeciRed-App

## Registro 1 – Implementación de acceso y navegación

- **Fecha:** [05/11]
- **Horas aproximadas:** [1 h 30 min]
- **Actividades realizadas:**
  - Implementación de la pantalla de inicio de sesión.
  - Creación de la pantalla de registro.
  - Validación de campos obligatorios.
  - Configuración de la navegación entre Activities mediante Intents.
- **Dificultades encontradas:** Ajustes en la navegación y validación de los datos ingresados.
- **Solución aplicada:** Revisión de los eventos de los botones y validaciones antes de iniciar la navegación.

## Registro 2 – Listado y detalle de publicaciones

- **Fecha:** [9/11]
- **Horas aproximadas:** [2 h]
- **Actividades realizadas:**
  - Implementación del RecyclerView.
  - Creación del Adapter y ViewHolder.
  - Incorporación de cinco publicaciones de ejemplo.
  - Implementación de la pantalla de detalle.
  - Envío de información mediante `putExtra()` y recuperación mediante `getExtra()`.
- **Dificultades encontradas:** Organización de los datos y transferencia de información entre Activities.
- **Solución aplicada:** Separación de los datos de ejemplo y utilización de Intents para enviar la información seleccionada.

## Registro 3 – Perfil y menú de navegación

- **Fecha:** [9/11]
- **Horas aproximadas:** [1 h]
- **Actividades realizadas:**
  - Implementación de la pantalla de perfil.
  - Configuración del menú de opciones.
  - Navegación hacia el perfil.
  - Implementación de la opción de cierre de sesión.
  - Ajustes de navegación entre las pantallas.
- **Dificultades encontradas:** Organización de las opciones del menú y retorno entre Activities.
- **Solución aplicada:** Revisión de los Intents y de los eventos asociados a cada opción.

## Observación final

La aplicación cuenta con pantallas de acceso, registro, inicio, perfil y detalle de publicaciones.
También dispone de un listado de publicaciones de ejemplo y navegación entre Activities.
Se continuará con las funcionalidades pendientes y la verificación del funcionamiento general.
