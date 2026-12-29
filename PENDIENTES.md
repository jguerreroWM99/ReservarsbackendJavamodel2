# Pendientes de proyectoReserva

Resumen para continuar el trabajo en otro equipo. Última actualización: 29/12/2026.

## Contexto

- Backend Spring Boot (Java 17, MySQL, JPA, Lombok) con frontend en `http://localhost:4200`.
- Es para un **hotel al paso que alquila por horas**, no para un hotel grande.
- `POR_NOCHE` se mantiene como tarifa simple. Las reservas futuras no son prioridad.
- Rama de trabajo: `mac`.

## Forma de trabajo con Claude

- Claude **no edita las clases**: indica archivo, línea, tipo de error y código para copiar.
- Los cambios los pega el usuario. Después, Claude compila y revisa.
- Avanzar por partes y verificar cada una antes de seguir.

## Hecho

### Prioridad alta
- `UsuarioController`: `@Valid` junto a `@RequestBody`.
- `UsuarioRequestDTO` con `@Email` y nuevo `UsuarioUpdateRequestDTO` (contraseña opcional al editar).
- `HabitacionRepository.buscarPorIdConBloqueo`: evita dos ingresos simultáneos en una habitación.
- `HabitacionService.aplicarCambioEstado`: valida el estado y no libera habitaciones con estadía en curso.
- `ReservaService`: ingreso con bloqueo y `montoExtraManual` no negativo.
- `ReservaRequestDTO`: `@Valid` en `acompanante`. El frontend debe enviar `null` si no hay acompañante.

### Prioridad media
- `HabitacionRequestDTO`: precios y horas base obligatorios.
- Validación de duplicados al actualizar usuarios, habitaciones y tipos de habitación.
- `ResourceNotFoundException` (404) y `GlobalExceptionHandler` con códigos 400, 404, 409 y 500.

Todo compila (`BUILD SUCCESS`).

## Pruebas por hacer

Claude solo compiló; no probó estos casos con la aplicación en marcha.

- [ ] Editar un usuario sin contraseña: guarda y conserva la anterior.
- [ ] Crear un usuario con correo inválido: 400.
- [ ] Editar un usuario con el documento de otro: 400 con mensaje claro.
- [ ] Editar un usuario sin cambiar documento ni correo: guarda.
- [ ] Pasar a `DISPONIBLE` una habitación con estadía en curso: 400.
- [ ] Cambiar el estado de una habitación inexistente: 404.
- [ ] Finalizar con `montoExtraManual=-10`: 400 y la estadía sigue en curso.
- [ ] Registrar un ingreso sin acompañante desde el frontend: funciona.
- [ ] Buscar un cliente inexistente desde el frontend: ahora devuelve 404, antes 400.
- [ ] Enviar un JSON mal formado: 400.

## Pendiente, en orden

1. **Prioridad baja:** incluir `MANTENIMIENTO` en `HabitacionService.obtenerConteoEstados`.
2. **Enums:** `EstadoHabitacion`, `EstadoReserva`, `Modalidad`, `MetodoPago` y `Rol` (`ADMIN`, `RECEPCIONISTA`, `LIMPIEZA`), con `@Enumerated(EnumType.STRING)`. Antes, comprobar los valores guardados en la base de datos.
3. **Seguridad:** Spring Security, BCrypt y JWT con los tres roles.
   - Hoy las contraseñas están en texto plano y el header `X-Rol` se puede falsificar.
   - Pasar la contraseña de la base de datos a una variable de entorno.
   - No publicar la aplicación antes de resolver esto.
4. **Rol LIMPIEZA:** ve solo habitaciones en `LIMPIEZA`, sin clientes ni montos. Puede pasarlas a `DISPONIBLE` o `MANTENIMIENTO`. Registrar quién limpió y cuándo.
5. **Verificación por correo** (`spring-boot-starter-mail`; Gmail SMTP, Brevo o Mailpit para pruebas):
   - El admin crea la cuenta pendiente y sin contraseña.
   - Llega un código de 6 dígitos que vence en 15 minutos, con intentos limitados.
   - El usuario define su contraseña y se activa la cuenta.
   - Usar el mismo mecanismo para recuperar la contraseña.
6. **Operación por horas:** tiempo restante y avisos, extender estadía, anular ingreso, caja por turno y consumos.
7. **Reportes:** ingresos por día, turno, método de pago y recepcionista; habitaciones más usadas; horas pico; duración promedio y recargos.

### Otras mejoras
- Relación real entre `HabitacionModel` y `TipoHabitacionModel` (hoy `tipo` es texto).
- Guardar en la reserva el precio por hora adicional vigente al ingreso.
- Decidir si `POR_NOCHE` cobra salida tardía.
- Tests de cobros y disponibilidad.
- Flyway en lugar de `ddl-auto=update`, Swagger y un README útil.

## Al configurar otro equipo

1. Clonar el repositorio y cambiar a la rama `mac`.
2. Tener Java 17 o superior y MySQL en el puerto 3306.
3. Ajustar la contraseña de MySQL en `application.properties` si es distinta.
4. La base `bd_hotelreserva` y sus tablas se crean al arrancar, pero sin datos. Exportarlos desde el equipo anterior si hacen falta.
