# Especificaciones Técnicas — jwt-oauth-rbac-demo

> Especificaciones técnicas para la implementación de Autenticación y Autorización Robustas.
> Basado en la Constitución del Proyecto y en la arquitectura de referencia observada.
> Patrón de diseño: **DDD (Domain-Driven Design)** + **Arquitectura Hexagonal (Ports and Adapters)**.
> Redactado en lenguaje natural, sin nombres de métodos de implementación específicos.

---

## 1. Introducción

Este documento define cómo se construirá el backend `jwt-oauth-rbac-demo`. Establece los bounded contexts, el modelo de dominio, los casos de uso, los adaptadores de entrada y salida, los endpoints de la API, la estrategia de seguridad (incluido RBAC y ABAC) y la persistencia.

El principio rector es: **el backend construye su propia sesión y firma su propio JWT**, independientemente de que el usuario se autentique de forma local (email + contraseña) o federada (Google / Microsoft mediante OAuth 2.0 + OpenID Connect).

---

## 2. Arquitectura General (Hexagonal + DDD)

### 2.1 Capas y dependencias

```
┌─────────────────────────────────────┐
│  Infrastructure (Adaptadores)       │
│  - Controladores REST               │
│  - Filtros de seguridad             │
│  - Entidades y repositorios JPA     │
│  - Configuración OAuth 2.0          │
│  - Adaptador JWT                    │
└───────────────▲─────────────────────┘
                │ depende de
┌───────────────┴─────────────────────┐
│  Application (Casos de uso)         │
│  - Iniciar sesión                   │
│  - Renovar sesión                   │
│  - Cerrar sesión                    │
│  - Autenticar con contraseña        │
│  - Buscar o crear usuario social    │
│  - Emitir token de acceso           │
└───────────────▲─────────────────────┘
                │ depende de
┌───────────────┴─────────────────────┐
│  Domain (Núcleo del negocio)        │
│  - Entidades: Usuario, Perfil,      │
│    Sesión, Persona, Datos Sociales  │
│  - Value Objects: Email, Contraseña,│
│    Código de Sesión, Hash de        │
│    Refresh Token, Nombre…           │
│  - Puertos de repositorio           │
│  - Puertos de casos de uso          │
│  - Enums: Tipo de autenticación,    │
│    Rol, Estado de sesión…           │
│  - Servicios de dominio: Máquina de │
│    estados de sesión, Servicio de   │
│    refresh token                    │
│  - Excepciones de dominio           │
└─────────────────────────────────────┘
```

**Regla de dependencia:** el Domain no depende de ninguna librería técnica (no JJWT, no Spring Security, no JPA). El Application depende solo del Domain. El Infrastructure depende del Application y del Domain, y contiene los adaptadores (controladores, entidades JPA, filtros, clientes OAuth 2.0, adaptador JWT).

### 2.2 Bounded Contexts

El dominio se divide en tres contextos delimitados:

| Contexto | Responsabilidad principal |
|----------|---------------------------|
| **Auth** | Autenticación de usuarios (local y federada), perfiles de usuario, personas, identidades externas (Google/Microsoft), roles y permisos de usuario. |
| **Session** | Gestión de sesiones propias del backend: creación, renovación, cierre, validación de sesión activa, refresh tokens, máquina de estados de sesión. |
| **Shared** | Servicios transversales sin reglas de negocio específicas: generación y validación de JWT, hash de contraseñas, manejo de excepciones globales, configuraciones de propiedades. |

---

## 3. Modelo de Dominio

### 3.1 Contexto Auth

#### Entidades

**Persona**
- Datos personales del usuario: nombre(s), apellido(s), correo electrónico, fecha de nacimiento, foto, estado de disponibilidad.
- Es la entidad raíz de datos de la persona.

**Perfil de Usuario**
- Perfil de autenticación vinculado a una Persona.
- Contiene: correo electrónico de usuario, hash de contraseña (puede estar vacío para usuarios solo sociales), referencia a la persona.

**Datos de Usuario Social**
- Datos obtenidos de un proveedor externo (Google/Microsoft) tras el login OIDC.
- Contiene: proveedor, identificador del sujeto en el proveedor, correo, nombre, apellidos, foto, indicador de correo verificado.

#### Value Objects

| Value Object | Descripción |
|--------------|-------------|
| Correo electrónico | Correo electrónico del usuario. |
| Hash de contraseña | Hash de la contraseña del usuario. |
| Nombre | Nombre o apellido (primero/segundo). |
| URL de foto | URL opcional de foto de perfil. |

#### Enums

| Enum | Valores |
|------|---------|
| Tipo de autenticación | Local, Google, Microsoft. |
| Rol de usuario | Usuario, Administrador (extensible a otros según necesidad). |

#### Puertos de salida (repositorios)

| Puerto | Operaciones |
|--------|-------------|
| Repositorio de Personas | Verificar si existe perfil por correo, buscar perfil por correo, crear persona, crear perfil de usuario. |
| Repositorio de Identidades Externas | Buscar perfil por proveedor y identificador externo, vincular identidad externa a un perfil local. |

#### Puertos de entrada (casos de uso)

| Caso de uso | Entrada | Salida | Descripción |
|-------------|---------|--------|-------------|
| Autenticar con contraseña | Correo, contraseña en texto plano | Perfil de usuario | Valida credenciales locales. |
| Buscar o crear usuario social | Datos de usuario social | Perfil de usuario | Crea o vincula usuario a partir de Google/Microsoft. |
| Crear persona | Datos de persona | Persona creada | Registra datos personales. |
| Crear perfil | Datos de perfil | Perfil creado | Registra perfil de autenticación. |

#### Excepciones de dominio (Auth)

- Credenciales inválidas
- Token inválido
- Token expirado
- Identidad social no verificada
- Perfil ya existente

---

### 3.2 Contexto Session

#### Entidad

**Sesión de Usuario**
- Representa una sesión propia del backend.
- Contiene: identificador, identificador de usuario, correo de usuario, código de sesión, hash del refresh token, estado, fechas de creación, actualización, expiración y revocación, tipo de autenticación.
- Operaciones de dominio:
  - Iniciar una sesión nueva.
  - Rehidratar una sesión desde la base de datos.
  - Rotar el refresh token.
  - Revocar la sesión.
  - Expirar la sesión.
  - Verificar si la sesión está activa en un momento dado.

#### Value Objects

| Value Object | Descripción |
|--------------|-------------|
| Código de sesión | Código único de sesión. |
| Hash del refresh token | Hash del refresh token (no se almacena el token en texto plano). |
| Credenciales de sesión | Resultado de una sesión: código de sesión, token de acceso, refresh token, fecha de expiración. |

#### Enums

| Enum | Valores |
|------|---------|
| Estado de sesión | Activa, Revocada, Expirada. |
| Evento de sesión | Renovación, Revocación, Expiración. |

#### Servicios de dominio

| Servicio | Responsabilidad |
|----------|-----------------|
| Máquina de estados de sesión | Define transiciones válidas entre estados de sesión. Solo una sesión activa puede cambiar de estado. |
| Servicio de refresh token | Genera refresh tokens aleatorios y calcula su hash para almacenamiento seguro. |

#### Puertos de salida (repositorios)

| Puerto | Operaciones |
|--------|-------------|
| Repositorio de sesiones | Guardar sesión, buscar por código de sesión, buscar con bloqueo para actualizar, verificar si está activa en un momento dado. |

#### Puertos de entrada (casos de uso)

| Caso de uso | Entrada | Salida | Descripción |
|-------------|---------|--------|-------------|
| Iniciar sesión | Identificador de usuario, correo, tipo de autenticación | Credenciales de sesión | Crea la sesión, genera refresh token, emite token de acceso y persiste. |
| Renovar sesión | Código de sesión, refresh token | Credenciales de sesión | Valida sesión activa, rota refresh token y emite nuevo token de acceso. |
| Cerrar sesión | Código de sesión, refresh token | Sin salida | Revoca la sesión e invalida el refresh token. |
| Verificar sesión activa | Código de sesión | Verdadero/Falso | Usado para validar que la sesión siga activa en cada request. |

#### Excepciones de dominio (Session)

- Sesión no encontrada
- Sesión inválida
- Sesión expirada

---

### 3.3 Contexto Shared

#### Interfaces (puertos)

| Puerto | Operaciones |
|--------|-------------|
| Servicio de token | Generar token firmado por el backend, validar y extraer contenido de un token. |
| Contenido del token | Identificador (subject), fecha de expiración, claims personalizados. |
| Servicio de hash | Verificar una contraseña contra su hash. |

#### Excepciones de dominio (Shared)

Excepciones técnicas traducidas a dominio (no se filtran al cliente detalles internos).

---

## 4. Capa de Aplicación (Casos de uso consolidados)

### 4.1 Contexto Auth

| Caso de uso | Puertos de salida necesarios | Descripción en lenguaje natural |
|-------------|------------------------------|---------------------------------|
| Autenticar con contraseña | Repositorio de personas, servicio de hash | Recibe correo y contraseña, busca el perfil, verifica que la contraseña coincida con el hash almacenado y devuelve el perfil si es válido. |
| Buscar o crear usuario social | Repositorio de identidades externas, repositorio de personas | Recibe datos de un proveedor externo, verifica que el correo esté verificado, busca si ya existe un usuario vinculado a ese proveedor; si no, busca por correo local; si tampoco existe, crea persona y perfil, y vincula la identidad externa. |
| Crear persona | Repositorio de personas | Almacena los datos personales de una nueva persona. |
| Crear perfil | Repositorio de personas | Almacena un nuevo perfil de autenticación vinculado a una persona. |

### 4.2 Contexto Session

| Caso de uso | Puertos de salida necesarios | Descripción en lenguaje natural |
|-------------|------------------------------|---------------------------------|
| Iniciar sesión | Repositorio de sesiones, servicio de refresh token, emisor de token de acceso | Crea un registro de sesión activa con un código único, genera un refresh token y su hash, emite el token de acceso propio del backend y guarda todo en la base de datos. |
| Renovar sesión | Repositorio de sesiones, servicio de refresh token, emisor de token de acceso | Valida que la sesión exista y esté activa, comprueba el refresh token, genera un nuevo hash de refresh token, emite un nuevo token de acceso y actualiza la sesión. |
| Cerrar sesión | Repositorio de sesiones | Marca la sesión como revocada e invalida el refresh token asociado. |
| Verificar sesión activa | Repositorio de sesiones | Consulta si una sesión dada está activa y no expirada en el momento actual. |

### 4.3 Contexto Shared

| Caso de uso / Servicio | Puertos de salida necesarios | Descripción en lenguaje natural |
|------------------------|------------------------------|---------------------------------|
| Generar token de acceso | Ninguno (usa servicio de token) | Recibe un identificador de usuario y claims personalizados, firma un JWT con las claves del backend y devuelve el token. |
| Validar y extraer token | Ninguno (usa servicio de token) | Recibe un token, verifica su firma y expiración, y devuelve el contenido si es válido. |
| Verificar contraseña | Ninguno (usa servicio de hash) | Recibe una contraseña en texto plano y un hash, y devuelve si coinciden. |

---

## 5. Capa de Infraestructura (Adaptadores)

### 5.1 Adaptadores de entrada (Controladores REST y seguridad)

| Adaptador | Responsabilidad |
|-----------|-----------------|
| Controlador de autenticación | Endpoints de login local, registro de usuario y consulta de perfil. |
| Controlador de sesiones | Endpoints de renovación y cierre de sesión. |
| Manejador de éxito de login OAuth 2.0 | Recibe la autenticación exitosa de Google/Microsoft, construye los datos de usuario social, llama al caso de uso de usuario social y responde con las credenciales de sesión. |
| Manejador de fallo de login OAuth 2.0 | Maneja errores de autenticación con proveedores externos y devuelve respuestas de error. |
| Filtro de autenticación JWT | Intercepta cada petición, extrae el token del encabezado Authorization, valida su firma y expiración, verifica que el código de sesión esté activo, y establece el contexto de seguridad si todo es correcto. |

### 5.2 Adaptadores de salida (Persistencia JPA)

| Entidad JPA | Tabla | Relaciones principales |
|-------------|-------|------------------------|
| Persona | persona | Uno a uno con Perfil de Usuario |
| Perfil de Usuario | user_profile | Uno a uno con Persona, uno a muchos con Sesión de Usuario, uno a muchos con Identidad Externa |
| Sesión de Usuario | user_session | Muchos a uno con Perfil de Usuario, muchos a uno con Tipo de Autenticación |
| Identidad Externa | user_identity | Muchos a uno con Perfil de Usuario, muchos a uno con Tipo de Autenticación |
| Tipo de Autenticación | type_authentication | Catálogo de tipos (Local, Google, Microsoft) |

**Índices y restricciones importantes:**
- Código de sesión único e indexado.
- Restricción única en identidad externa por proveedor y identificador externo.
- Índices en estado y fecha de expiración de sesiones para limpieza eficiente.

### 5.3 Adaptador JWT (firma y validación del token propio del backend)

El backend usa sus propias claves para firmar y validar el JWT de acceso. No depende de las claves del proveedor externo para este token.

**Claims incluidos en el JWT propio del backend:**
- Identificador del usuario (sub).
- Rol del usuario.
- Código de sesión.
- Tipo de token (acceso).
- Fecha de emisión y expiración.

### 5.4 Configuración de seguridad (Spring Security)

- Sin sesiones HTTP estatales para la API (modelo stateless con JWT).
- CSRF deshabilitado (API REST).
- Endpoints públicos: login local, registro, flujo OAuth 2.0 (redirect y callback), renovación y cierre de sesión.
- Cualquier otro endpoint requiere autenticación válida.
- El filtro JWT se ejecuta antes del filtro estándar de autenticación de Spring.

### 5.5 Cliente OAuth 2.0 / OIDC (proveedores externos)

- Registro de clientes para Google y Microsoft.
- Flujo: Authorization Code.
- Redirect URI configurada por proveedor.
- Scopes: openid, profile, email.
- Validación del id_token: firma contra el conjunto de claves públicas del proveedor, verificación del emisor.
- Para Microsoft: validación adicional del identificador de inquilino (tenant).
- El id_token del proveedor solo valida la identidad federada; el token de sesión para la API es el JWT propio del backend.

---

## 6. Especificación de Endpoints API

### 6.1 Autenticación

| Método | Endpoint | Descripción | Autenticación requerida |
|--------|----------|-------------|-------------------------|
| POST | /auth/login | Login local con correo y contraseña. Devuelve token de acceso propio del backend, refresh token y datos de sesión. | No |
| POST | /auth/signup | Registro de nuevo usuario (persona y perfil). | No |
| GET | /oauth2/{proveedor} | Inicia login federado con Google o Microsoft. | No |
| GET | /login/oauth2/callback/{proveedor} | Callback de OAuth 2.0. El backend valida el id_token y emite su propio token de sesión. | No |

### 6.2 Gestión de sesión

| Método | Endpoint | Descripción | Autenticación requerida |
|--------|----------|-------------|-------------------------|
| POST | /sessions/refresh | Renueva el token de acceso usando código de sesión y refresh token. | Sí (sesión activa) |
| POST | /sessions/close | Cierra o revoca la sesión actual. | Sí (sesión activa) |

### 6.3 Recursos protegidos (ejemplos)

| Método | Endpoint | Descripción | Rol requerido |
|--------|----------|-------------|---------------|
| GET | /api/hello | Endpoint de prueba protegido. Devuelve el identificador del usuario autenticado. | Cualquier usuario autenticado |
| GET | /api/admin/* | Endpoints de administración del sistema. | Administrador |

---

## 7. Especificación de Seguridad: RBAC y ABAC

### 7.1 Estrategia general de autorización

El backend emite su propio JWT y es el responsable de decidir qué puede hacer cada usuario autenticado. La autorización se construye en dos capas complementarias:

1. **RBAC (Basado en Roles):** decisión basada en el rol asignado al usuario.
2. **ABAC (Basado en Atributos):** decisión basada en atributos del usuario, del recurso, de la acción y del contexto.

Ambas se evalúan sobre el JWT propio del backend y, cuando sea necesario, sobre información adicional de la base de datos.

### 7.2 RBAC — Control de acceso basado en roles

#### Modelo de datos propuesto

| Tabla / Elemento | Descripción |
|------------------|-------------|
| Usuario | Cada usuario tiene asignado uno o más roles. |
| Rol | Catálogo de roles del sistema (ej. Usuario, Administrador, Auditor). |
| Usuario-Rol | Relación muchos a muchos entre usuarios y roles. |

#### Flujo del rol en el JWT

1. Al iniciar sesión (local o federada), el backend consulta el rol o roles del usuario.
2. Al firmar el JWT propio del backend, se incluye un claim con el rol o los roles del usuario (por ejemplo, un claim llamado "role" con el valor del rol, o una lista de roles).
3. El cliente envía este JWT en cada petición a la API.
4. El filtro de autenticación lee el rol del token y lo usa para construir las autoridades de seguridad del usuario.

#### Protección de endpoints por rol

Los endpoints se clasifican según el rol mínimo requerido para acceder:

| Endpoint | Rol mínimo requerido | Descripción |
|----------|---------------------|-------------|
| Endpoints públicos (login, registro, OAuth) | Ninguno | Acceso sin autenticación. |
| Endpoints de perfil propio | Usuario autenticado | Cualquier usuario con sesión activa. |
| Endpoints de administración de usuarios | Administrador | Solo usuarios con rol Administrador. |
| Endpoints de administración de roles | Administrador | Solo usuarios con rol Administrador. |
| Endpoints de auditoría | Administrador o Auditor | Usuarios con rol Administrador o Auditor. |

#### Casos de uso de RBAC (lenguaje natural)

| Caso de uso | Descripción |
|-------------|-------------|
| Consultar rol de un usuario | Dado un usuario, devuelve los roles asignados. |
| Asignar rol a un usuario | Dado un usuario y un rol, crea la asignación si no existe. |
| Remover rol de un usuario | Dado un usuario y un rol, elimina la asignación. |
| Listar usuarios por rol | Dado un rol, devuelve todos los usuarios que lo poseen. |
| Verificar si un usuario tiene un rol | Dado un usuario y un rol, devuelve verdadero o falso. |

### 7.3 ABAC — Control de acceso basado en atributos

#### Modelo de atributos

La decisión de acceso se basa en cuatro categorías de atributos:

| Categoría | Ejemplos de atributos |
|----------|----------------------|
| Sujeto (usuario) | Rol, departamento, antigüedad, sede, nivel de acceso. |
| Recurso | Tipo de documento, monto, propietario, estado, categoría. |
| Acción | Leer, escribir, aprobar, eliminar, exportar. |
| Entorno / Contexto | Hora del día, día de la semana, dirección IP, ubicación geográfica, dispositivo, conexión segura. |

#### Ejemplo de política ABAC

"Un gerente de departamento puede aprobar facturas de su propio departamento con un monto menor a 1,000 unidades, solo entre las 8:00 y las 18:00, y desde la red corporativa."

#### Motor de políticas (propuesta)

Se requiere un componente que:
1. Reciba el usuario autenticado, el recurso, la acción y el contexto de la petición.
2. Evalúe las políticas definidas para esa combinación.
3. Devierta Permitir o Denegar, con una razón si es denegado.

Este motor se integra en el punto de decisión de autorización de la aplicación, después de la validación del JWT y del rol.

#### Casos de uso de ABAC (lenguaje natural)

| Caso de uso | Descripción |
|-------------|-------------|
| Definir política de acceso | Crear una regla que indique quién puede hacer qué sobre qué recurso bajo qué condiciones. |
| Consultar políticas activas | Listar todas las políticas de acceso vigentes. |
| Evaluar acceso para una petición | Dado usuario, recurso, acción y contexto, decidir si se permite o deniega el acceso. |
| Actualizar política | Modificar condiciones de una política existente. |
| Eliminar política | Retirar una política de acceso que ya no sea necesaria. |

### 7.4 Diferencia entre RBAC y ABAC

| Dimensión | RBAC | ABAC |
|-----------|------|------|
| Unidad de decisión | Rol asignado al usuario | Atributos + política de acceso |
| Granularidad | Media (por rol) | Alta (por contexto y atributos) |
| Complejidad inicial | Baja | Media-alta |
| Escalabilidad al crecer roles | Limitada (puede haber muchos roles) | Buena (se reutilizan atributos y políticas) |
| Caso típico | "Los editores pueden editar artículos" | "Los gerentes de departamento X pueden aprobar facturas menores a 1,000 entre las 8 y las 18" |

### 7.5 Orden de implementación sugerido

1. **Etapa 4 — RBAC simple:** roles básicos (Usuario, Administrador), claim de rol en el JWT, protección de endpoints por rol.
2. **Etapa 5 — ABAC:** motor de políticas, atributos de usuario y recurso, reglas dinámicas por contexto.

---

## 8. Flujo del JWT propio del backend (emisor y firmante)

Independientemente de si el usuario se autenticó de forma local o mediante Google/Microsoft, el flujo siempre termina con el backend emitiendo su propio token:

1. **Login local:** el backend valida las credenciales contra su propia base de datos.
2. **Login federado (OIDC):** el backend redirige al proveedor (Google o Microsoft), recibe el id_token, lo valida y obtiene el perfil del usuario.
3. **Segundo factor (MFA):** si está habilitado, el backend exige el código del segundo factor antes de continuar.
4. **Construcción de la sesión:** el backend crea el contexto de sesión (usuario, roles, atributos, factores verificados).
5. **Emisión del JWT propio:** el backend firma un JWT con sus propias claves que incluye información como el usuario, el rol, el código de sesión, la fecha de emisión y expiración. Este es el token de sesión propio del backend.
6. **Uso del cliente:** el cliente envía este JWT en el encabezado Authorization: Bearer <token> a cada endpoint protegido.
7. **Validación en el backend:** cada petición se valida contra la firma y expiración del JWT propio del backend, y se confirma que la sesión siga activa, sin depender del proveedor externo en cada petición.

**Propósito:** desacoplar la autenticación del cliente de la identidad del proveedor externo. El backend controla totalmente la sesión, su expiración, revocación y la información que contiene el token.

---

## 9. Persistencia y Base de Datos

- Motor: PostgreSQL.
- ORM: Spring Data JPA.
- Migraciones: Flyway (scripts versionados).
- Esquema mínimo (tablas):
  - tipo_autenticación: catálogo de tipos de autenticación.
  - persona: datos de personas.
  - perfil_usuario: perfiles de autenticación.
  - sesión_usuario: sesiones propias del backend.
  - identidad_externa: identidades externas vinculadas (Google/Microsoft).
  - rol: catálogo de roles (para RBAC).
  - usuario_rol: relación entre usuarios y roles (para RBAC).
- Todas las tablas con campos de auditoría (fecha de creación, fecha de actualización) y fecha de revocación para sesiones.
- Pruebas con Testcontainers (PostgreSQL real).

---

## 10. Pruebas

- Pruebas unitarias de dominio: entidades, value objects, máquinas de estados, casos de uso (con simuladores de repositorios).
- Pruebas de integración con base de datos real (Testcontainers con PostgreSQL): repositorios JPA, controladores REST, flujo completo de login local y federado.
- Pruebas de seguridad: validación del JWT propio del backend, rechazo de tokens inválidos o expirados, rechazo de sesiones revocadas, protección de endpoints por rol.

---

## 11. Siguiente paso

Una vez revisadas y aprobadas estas especificaciones técnicas:

1. Activar la **Etapa 1** (fundación: login local y JWT propio del backend).
2. Implementar los adaptadores de salida (entidades y repositorios JPA).
3. Implementar los casos de uso de sesión y autenticación local.
4. Implementar el filtro JWT y configuración de seguridad.
5. Implementar los controladores REST de login y sesión.
6. Ejecutar pruebas con Testcontainers.

---

*Documento de especificaciones técnicas — versión inicial.*
