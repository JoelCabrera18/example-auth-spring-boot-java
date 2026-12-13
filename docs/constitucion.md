# Constitución del Proyecto — jwt-oauth-rbac-demo

> Carta de constitución y alcance del proyecto de Autenticación y Autorización Robustas.
> Este documento es la fuente de verdad para decisiones de arquitectura de seguridad y hoja de ruta de entrega.

---

## 1. Propósito

Definir la visión del producto, el alcance de trabajo, el modelo de autenticación y autorización (más allá del JWT básico: OAuth 2.0, OpenID Connect, MFA, RBAC, ABAC y el **JWT propio de sesión emitido por el backend**) y las etapas de entrega del proyecto `jwt-oauth-rbac-demo`. Todo cambio de arquitectura de seguridad o de hoja de ruta debe contrastarse con este documento.

---

## 2. Visión del producto

Construir una aplicación robusta de autenticación y autorización basada en estándares abiertos, sobre Spring Boot, Spring Security, Spring Data JPA, Flyway, PostgreSQL y SpringDoc OpenAPI.

La aplicación no se limita a emitir y validar un JWT "suelto" de un proveedor externo. La idea principal es que **el backend sea quien construya la sesión y firme su propio JWT**, independientemente de cómo se autentique el usuario:

* **Autenticación primaria**: puede ser **local** (credenciales propias validadas por el backend) o **federada** mediante proveedores externos como **Google** o **Microsoft / Azure AD** (usando OAuth 2.0 y OpenID Connect).
* **Sesión propia del backend**: una vez validada la identidad (sea local o federada), el backend construye su propia sesión y emite un **JWT firmado por él mismo** que representa la sesión autenticada. No se delega la emisión del token de sesión al proveedor externo; el backend es la autoridad de su propio token.
* **OAuth 2.0** como marco de autorización delegada para el login con proveedores externos.
* **OpenID Connect (OIDC)** como capa de autenticación federada para obtener el perfil del usuario de Google o Microsoft.
* **MFA (Autenticación Multifactor)** como segunda capa de seguridad.
* **RBAC (control de acceso basado en roles)** y **ABAC (control de acceso basado en atributos)** para decidir, de forma granular, qué puede hacer cada usuario autenticado sobre cada recurso.

El proveedor de identidad externo solo se encarga de autenticar al usuario. Una vez validado, **el backend construye la sesión y firma su propio JWT** que el cliente usará para acceder a la API protegida.

---

## 3. Alcance del proyecto

### 3.1 Dentro del alcance

| Área | Qué se incluye |
|------|----------------|
| **Autenticación local** | Login con credenciales propias (email y contraseña) validadas por el backend. |
| **Login federado (Google / Microsoft)** | Autenticación con cuentas de Google o Microsoft mediante OAuth 2.0 y OpenID Connect. El backend valida la identidad del proveedor y crea o vincula el usuario localmente. |
| **JWT propio de sesión del backend** | El backend construye su propia sesión y firma un JWT propio tras validar la identidad. El cliente presenta este JWT firmado por el backend para acceder a los endpoints protegidos. El backend es el emisor y firmante del token. |
| **Validación de sesión en cada request** | Cada petición con el JWT propio del backend se valida para confirmar que la firma es correcta, que no haya expirado y que la sesión siga activa (no cerrada ni revocada). |
| **OAuth 2.0** | Flujo de autorización delegada para conectar con proveedores externos de identidad. |
| **OpenID Connect (OIDC)** | Capa de autenticación federada sobre OAuth 2.0 para obtener el perfil del usuario (nombre, correo, identificador único) de Google o Microsoft. |
| **MFA (Autenticación Multifactor)** | Segunda capa de autenticación (algo que sabes + algo que tienes) para reducir el riesgo de credenciales comprometidas. |
| **RBAC (control de acceso basado en roles)** | Los permisos se agrupan en roles y los roles se asignan a los usuarios. El acceso se decide por la pertenencia a un rol. |
| **ABAC (control de acceso basado en atributos)** | Políticas de acceso basadas en atributos del usuario, del recurso, de la acción y del contexto (ej. departamento, horario, ubicación). |
| **Seguridad de la API** | Documentación de los esquemas de seguridad en SpringDoc OpenAPI para que los consumidores sepan cómo autenticarse. |
| **Persistencia** | Base de datos PostgreSQL con Spring Data JPA y Flyway para usuarios, roles, atributos, factores MFA y sesiones propias del backend. |
| **Pruebas** | Pruebas con base de datos real (Testcontainers con PostgreSQL) y pruebas de seguridad. |

### 3.2 Fuera del alcance (por ahora)

* Alojamiento propio de un proveedor de identidad (IdP) como servicio.
* SSO empresarial basado en SAML.
* Recuperación de cuenta y restablecimiento de contraseña por correo electrónico.
* Auditoría de eventos de seguridad avanzada o integración con SIEM.
* Gestión de sesiones con estado en servidor (cookies de sesión); el modelo es sin estado mediante JWT propio del backend.

---

## 4. Autenticación y autorización robustas

### 4.1 Más allá del JWT básico

Un JWT por sí solo no es autenticación completa ni autorización. Este proyecto adopta una estrategia en capas donde **el backend es siempre el emisor y firmante del token de sesión**:

1. **Sesión propia del backend (JWT firmado por el backend)**: tras validar la identidad (local o federada), el backend construye su propia sesión y firma un JWT propio. Este es el token que el cliente presenta en cada request a la API.
2. **Autenticación**: puede ser local (credenciales propias validadas por el backend) o federada mediante OIDC que valida quién es el usuario (Google o Microsoft).
3. **Autorización delegada**: OAuth 2.0 valida qué aplicación puede actuar en nombre del usuario.
4. **Segundo factor (MFA)**: reduce el riesgo de credenciales comprometidas.
5. **Control de acceso fino**: RBAC y ABAC deciden qué puede hacer el usuario autenticado sobre cada recurso.

### 4.2 OAuth 2.0

Marco de autorización que permite a una aplicación cliente obtener acceso limitado a recursos en nombre del usuario, sin exponer su contraseña. Se usa para el login federado con proveedores externos.

### 4.3 OpenID Connect (OIDC)

Capa de autenticación sobre OAuth 2.0. Añade el id_token con los datos del usuario autenticado. Permite federar identidad con Google o Microsoft sin que la aplicación gestione contraseñas de esos proveedores.

**Importante**: el id_token del proveedor externo solo se usa para validar la identidad federada. El token de sesión que el cliente usa para llamar a la API es el **JWT propio firmado por el backend**, no el id_token del proveedor.

### 4.4 MFA — Autenticación Multifactor

Capa adicional que exige al menos dos factores de categorías distintas (algo que sabes, algo que tienes, algo que eres) antes de otorgar acceso pleno.

### 4.5 Modelos de control de acceso

#### RBAC — Basado en Roles

Los permisos se agrupan en roles y los roles se asignan a los usuarios. El acceso se decide por la pertenencia a un rol. Es simple de modelar y auditar.

#### ABAC — Basado en Atributos

El acceso se decide evaluando atributos del usuario, del recurso, de la acción y del entorno mediante políticas. Es más granular y dinámico, pero también más complejo de definir.

| Dimensión | RBAC | ABAC |
|-----------|------|------|
| Unidad de decisión | Rol | Atributos + política |
| Granularidad | Media (por rol) | Alta (por contexto) |
| Complejidad inicial | Baja | Media-alta |
| Caso típico | "Los editores pueden editar artículos" | "Los gerentes de departamento X pueden aprobar facturas menores a $1,000 entre las 8 y las 18" |

### 4.6 Flujo del JWT propio del backend

Independientemente de si el usuario se autenticó de forma local o mediante Google/Microsoft, el flujo siempre termina con el backend emitiendo su propio token:

1. **Login local**: el backend valida las credenciales contra su propia base de datos.
2. **Login federado (OIDC)**: el backend redirige al proveedor (Google o Microsoft), recibe el id_token, lo valida y obtiene el perfil del usuario.
3. **Segundo factor (MFA)**: si está habilitado, el backend exige el código del segundo factor antes de continuar.
4. **Construcción de la sesión**: el backend crea el contexto de sesión (usuario, roles, atributos, factores verificados).
5. **Emisión del JWT propio**: el backend firma un JWT con sus propias claves que incluye información como el usuario, el rol, la fecha de emisión y expiración. Este es el token de sesión propio del backend.
6. **Uso del cliente**: el cliente envía este JWT en el header `Authorization: Bearer <jwt-propio>` a cada endpoint protegido.
7. **Validación en el backend**: cada request se valida contra la firma y expiración del JWT propio del backend, y se confirma que la sesión siga activa, sin depender del proveedor externo en cada petición.

**Propósito**: desacoplar la autenticación del cliente de la identidad del proveedor externo. El backend controla totalmente la sesión, su expiración, revocación y la información que contiene el token.

---

## 5. Etapas de entrega

El trabajo se organizará en etapas lógicas que se irán activando una a otra:

### Etapa 1 — Fundación: login local y JWT propio del backend

**Objetivo:** Que el backend autentique usuarios de forma local (email + contraseña), construya su propia sesión, firme su propio JWT de acceso y valide ese JWT en cada request.

* Autenticación local con credenciales propias.
* El backend construye su propia sesión y firma el JWT propio.
* Endpoint protegido que solo se accede con el JWT propio del backend válido.
* Documentación de seguridad en OpenAPI.

**Criterios de aceptación:** login local válido devuelve un JWT propio del backend; usar ese JWT en un endpoint protegido devuelve 200; usar un token inválido o no enviar token devuelve 401.

---

### Etapa 2 — Identidad federada con OpenID Connect (Google y Microsoft)

**Objetivo:** Autenticar usuarios mediante Google y Microsoft, crear o vincular el usuario localmente y emitir el JWT propio del backend.

* Registro de proveedores OAuth 2.0 (Google y Microsoft).
* Validación del id_token del proveedor.
* Obtención del perfil del usuario (nombre, correo, identificador único).
* Creación o vinculación de usuario local en la base de datos del backend.
* Emisión del JWT propio del backend tras el login federado.

**Criterios de aceptación:** login con Google o Microsoft redirige al proveedor, retorna al backend, crea o vincula el usuario local y devuelve el JWT propio del backend.

---

### Etapa 3 — MFA (Autenticación Multifactor)

**Objetivo:** Exigir un segundo factor tras la autenticación primaria (local u OIDC) antes de emitir el JWT propio del backend.

* Registro y verificación del segundo factor (por ejemplo, una aplicación autenticadora).
* El JWT propio del backend solo se emite después de completar el MFA.

**Criterios de aceptación:** tras autenticarse, el usuario debe completar el segundo factor para recibir el JWT de acceso; sin él, no se emite el token.

---

### Etapa 4 — Control de acceso basado en roles (RBAC)

**Objetivo:** Proteger endpoints y recursos por rol de usuario.

* Asignación de roles a los usuarios (por ejemplo, usuario común, administrador).
* El JWT propio del backend incluye el rol del usuario.
* Los endpoints se protegen según el rol del usuario autenticado.

**Criterios de aceptación:** un usuario con rol de administrador accede a endpoints de administración; un usuario común recibe acceso denegado en esos endpoints.

---

### Etapa 5 — Control de acceso basado en atributos (ABAC)

**Objetivo:** Decisiones de acceso granulares basadas en atributos del usuario, del recurso, del entorno y del contexto.

* Políticas de acceso que evalúan atributos y contexto.
* Ejemplo: un gerente puede aprobar facturas de su departamento solo en horario laboral.

**Criterios de aceptación:** una política ABAC permite o deniega el acceso según atributos y contexto, independientemente del rol estático del usuario.

---

### Etapa 6 — Endurecimiento y cierre

**Objetivo:** Revisión de seguridad, pruebas, auditoría y documentación final.

* Registro de eventos de seguridad (login, MFA, denegaciones de acceso).
* Rotación y revocación de tokens.
* Documentación final de cómo consumir la API de forma segura.
* Revisión final del alcance y ajustes si es necesario.

---

## 6. Siguiente paso

Este documento necesita **revisión y aprobación** antes de comenzar a construir. Una vez aprobado:

1. Se promueve la visión y el alcance a los artefactos de planificación del proyecto.
2. Se activa la **Etapa 1** (fundación con login local y JWT propio del backend).
3. Se comienza el primer trabajo de desarrollo.

---

## 7. Gobernanza

Cualquier cambio a este documento (alcance, etapas, modelo de seguridad) requiere registro explícito y revisión. El proyecto avanza de forma progresiva, incorporando cambios solo cuando sean compatibles con lo ya construido, salvo que se registre una decisión diferente.

---

*Documento de constitución — versión inicial. Revisar al activar cada nueva etapa.*
