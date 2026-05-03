# Booking Platform - Microservices

Este proyecto es una plataforma de reservas basada en una arquitectura de **Microservicios** utilizando **Spring Boot**, **MySQL** y **Docker**.

## Arquitectura del Sistema

La solución está dividida en 4 microservicios independientes que se comunican entre sí:

1.  **User Service (Puerto 8081):** Gestión de usuarios y preferencias.
2.  **Inventory Service (Puerto 8083):** Gestión de habitaciones y disponibilidad.
3.  **Booking Service (Puerto 8082):** Orquestador de reservas. Valida datos con User e Inventory Service.
4.  **Notification Service (Puerto 8084):** Envío asíncrono de notificaciones tras eventos del sistema.

## Tecnologías Utilizadas

*   **Java 17** & **Spring Boot 3.2.0**
*   **Spring Data JPA:** Para la persistencia de datos.
*   **MySQL 8.4:** Base de datos relacional.
*   **Docker & Docker Compose:** Para la orquestación de contenedores.
*   **Lombok:** Para la reducción de código boilerplate.
*   **RestTemplate:** Para la comunicación síncrona entre servicios.

## Buenas Prácticas Aplicadas

*   **Arquitectura en Capas:** Separación clara entre `Controller`, `Service` y `Repository`.
*   **Comunicación Asíncrona:** El servicio de notificaciones utiliza `@Async` para no bloquear el flujo principal.
*   **Seguridad:** 
    *   Protección contra **SQL Injection** mediante el uso de queries parametrizadas.
    *   Eliminación de algoritmos de hashing obsoletos (MD5).
*   **Resiliencia:** Configuración de timeouts en la conexión a la base de datos y reintentos en Docker.
*   **Docker Network:** Comunicación interna entre servicios utilizando nombres de host de Docker.

##  Instalación y Ejecución

Para levantar todo el ecosistema (servicios + base de datos), asegúrate de tener Docker instalado y ejecuta:

```bash
docker-compose up --build
```

El sistema estará listo cuando veas los logs de "Started ...ServiceApplication".

## Pruebas de API (Endpoints principales)

### 1. Crear Usuario
```bash
curl -X POST http://localhost:8081/users -H "Content-Type: application/json" -d '{"name": "Juan Perez", "email": "juan@example.com"}'
```

### 2. Crear Habitación
```bash
curl -X POST http://localhost:8083/rooms -H "Content-Type: application/json" -d '{"name": "Suite Real", "category": "Lujo", "capacity": 2, "basePrice": 150.0}'
```

### 3. Crear Reserva (Flujo completo)
```bash
curl -X POST http://localhost:8082/bookings -H "Content-Type: application/json" -d '{"userId": 1, "roomId": 1, "checkIn": "2024-06-01", "checkOut": "2024-06-05"}'
```

### 4. Consultar Notificaciones
```bash
curl http://localhost:8084/notifications?userId=1
```

---
*Proyecto corregido y optimizado siguiendo estándares de desarrollo profesional.*
