# 👤 ESI-Usuarios: Microservicio de Autenticación, Usuarios y Seguridad

[![Java](https://img.shields.io/badge/Java-19-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Security](https://img.shields.io/badge/Security-Spring%20Security%20%7C%20OWASP-red.svg)](https://owasp.org/)
[![Database](https://img.shields.io/badge/Database-SQL%20Server%20%7C%20H2-blue.svg)](https://www.microsoft.com/sql-server)

Microservicio backend de autenticación, control de identidades y seguridad para la **plataforma distribuida de venta de entradas para eventos**, desarrollado colaborativamente en la Escuela Superior de Informática (UCLM).

Este servicio implementa control de sesiones, mitigación de vulnerabilidades **OWASP Top 10**, validación de entropía de contraseñas y ciclo completo de recuperación de cuentas por email.

---

## 🌐 Ecosistema de la Plataforma

Este microservicio opera en conjunto con:

* 🖥️ **Frontend SPA:** [dpm124/esife](https://github.com/dpm124/esife) (Angular 21 + SSR + Stripe Elements + Cola Virtual).
* 🎟️ **Microservicio de Entradas:** [dpm124/esientradas](https://github.com/dpm124/esientradas) (Spring Boot 3 + MySQL + Stripe API & Webhooks).
* 👤 **Microservicio de Usuarios:** [dpm124/esiusuarios](https://github.com/dpm124/esiusuarios) *(este repositorio)*.

---

## 🛡️ Seguridad y Buenas Prácticas (OWASP Top 10)

El servicio fue diseñado con especial foco en estándares de ciberseguridad y robustez:

* **Mitigación de OWASP A01 / A05:**
  * Cabeceras de protección HTTP configuradas (`X-Frame-Options: DENY` contra Clickjacking).
  * API stateless con gestión de sesiones temporizadas.
  * Autenticación segura entre microservicios mediante secreto compartido en cabecera (`X-Internal-Secret`).
* **Protección Criptográfica de Credenciales:**
  * Hashing de contraseñas mediante **BCrypt**.
  * Análisis de robustez y entropía de contraseñas mediante la biblioteca `nbvcxz` para impedir claves débiles o predecibles.
* **Auditoría Continua de Vulnerabilidades:**
  * Integración en el ciclo de construcción Maven con el plugin **OWASP Dependency-Check** (`org.owasp:dependency-check-maven:10.0.4`) para escaneo de CVEs en dependencias transitivas.
* **Cifrado en Tránsito:**
  * Conexiones cifradas hacia Microsoft SQL Server (`encrypt=true; trustServerCertificate=true`).

---

## 🚀 Funcionalidades Principales

* Registro de usuarios con validación de requisitos de seguridad.
* Autenticación de credenciales y generación de tokens de sesión con expiración configurable.
* Flujo seguro de recuperación de contraseñas mediante tokens temporales enviados por correo electrónico (`JavaMailSender`).
* Doble perfil de persistencia: Entorno productivo sobre **SQL Server** y entorno de tests sobre base de datos en memoria **H2**.

---

## ⚙️ Configuración y Ejecución

### Variables de Entorno

```properties
# Base de datos SQL Server
DB_ESIUSUARIOS_USERNAME=tu_usuario_sqlserver
DB_ESIUSUARIOS_PASSWORD=tu_contraseña_sqlserver

# Servicio de Correo (SMTP)
EMAIL_USERNAME=tu_correo@gmail.com
EMAIL_PASSWORD=tu_app_password
```

### Ejecutar con Maven Wrapper

```bash
# Compilar y validar dependencias contra OWASP
./mvnw clean package

# Lanzar el microservicio (puerto 8081 por defecto)
./mvnw spring-boot:run
```
