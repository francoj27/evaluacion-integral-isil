# Evaluación Integral - ISIL

## Desarrollo de Aplicaciones Empresariales Avanzado

**Alumno:** Walter Franco Jumpa Corzo  
**NRC:** 4622

## 1. Descripción del proyecto

Sistema de gestión de pedidos basado en una arquitectura de
microservicios, que permite registrar pedidos, gestionar
inventario, registrar revisiones y consultar reportes.

## 2. Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Cloud
- Spring Cloud Gateway
- Netflix Eureka
- Spring Data JPA
- JdbcTemplate
- H2 Database
- Maven
- JUnit
- Postman
- IntelliJ IDEA

## 3. Arquitectura del sistema

El proyecto está compuesto por seis aplicaciones:

- discovery-server: registro y descubrimiento de servicios.
- api-gateway: punto de entrada a los microservicios.
- inventario-service: gestión de productos e inventario.
- pedidos-service: registro y revisión de pedidos.
- pedidos-reportes-service: consultas y reportes.
- pedidos-web-client: interfaz web del sistema.

## 4. Funcionalidades implementadas

- Registro de pedidos.
- Cálculo del importe total.
- Registro de revisiones de pedidos.
- Validación de observaciones.
- Control de revisiones duplicadas.
- Listado de pedidos pendientes y revisados.
- Consulta de reportes.
- Manejo de transacciones mediante commit y rollback.
- Manejo de códigos de respuesta HTTP.

## 5. Orden de ejecución

Ejecutar las aplicaciones en el siguiente orden:

1. discovery-server
2. inventario-service
3. pedidos-service
4. pedidos-reportes-service
5. api-gateway
6. pedidos-web-client

Cada aplicación puede abrirse como un proyecto Maven
independiente en IntelliJ IDEA y ejecutarse mediante
spring-boot:run.

API Gateway:
http://localhost:18080

## 6. Pruebas automatizadas

Se realizaron tres pruebas automatizadas:

- Confirmación de la transacción (commit).
- Reversión de la transacción (rollback).
- Validación HTTP 409 para revisiones duplicadas.

Resultado:

Tests run: 3
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS

## 7. Pruebas con Postman

La carpeta Postman contiene la colección y el entorno
utilizados para validar los endpoints mediante el API Gateway.

Se ejecutaron nueve solicitudes:

1. Registro de pedido.
2. Revisión válida.
3. Revisión duplicada.
4. Observación vacía.
5. ID inexistente.
6. Estado inválido.
7. Listado de pedidos revisados.
8. Listado de pedidos pendientes.
9. Resumen de pedidos.

Resultados:

- Solicitudes ejecutadas: 9
- Validaciones exitosas: 14
- Validaciones fallidas: 0
- Errores: 0

## 8. Conclusión

El sistema permite gestionar pedidos y sus revisiones
mediante una arquitectura de microservicios, garantizando
la consistencia de las operaciones de revisión mediante
transacciones y validaciones de negocio.