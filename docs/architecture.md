# SolarFlow — Arquitectura del Sistema

Este documento describe en detalle la arquitectura técnica, los componentes clave, los patrones de diseño y los flujos de datos de **SolarFlow ERP**.

---

## 1. Visión General de la Arquitectura

SolarFlow sigue una arquitectura de capas bien definida (_N-Tier Layered Architecture_) complementada con un enfoque orientado a eventos (_Event-Driven Architecture_) para automatizaciones externas y un módulo integrado de inteligencia artificial.

```mermaid
flowchart TD
    subgraph Frontend["Frontend (Next.js 16 - App Router)"]
        UI["Interfaz de Usuario (React + Tailwind CSS)"]
        State["Auth Context & Service Layer"]
    end

    subgraph Backend["Backend (Spring Boot 3.4 - Java 21)"]
        Security["Spring Security (JWT Filter & OAuth2)"]
        Controllers["REST Controllers (/api/*)"]
        Services["Business Services (Transaction Layer)"]
        Repositories["Spring Data JPA Repositories"]
        Events["ApplicationEventPublisher (Spring Events)"]
        AI["AiAssistantService & OpenAiClient"]
        Webhooks["WebhookEventListener & WebhookPublisher"]
    end

    subgraph External["Servicios Externos & Datos"]
        DB[(PostgreSQL 17)]
        OpenAI["OpenAI API (gpt-4o-mini)"]
        n8n["n8n Automation Engine"]
    end

    UI --> State
    State -->|HTTP REST / JWT| Security
    Security --> Controllers
    Controllers --> Services
    Services --> Repositories
    Repositories --> DB

    Services -->|Publica eventos| Events
    Events -->|AFTER_COMMIT / Async| Webhooks
    Webhooks -->|HTTP POST| n8n

    Controllers -->|/api/ai/chat| AI
    AI --> Services
    AI -->|HTTPS REST| OpenAI
```

---

## 2. Capas del Backend (Spring Boot)

1. **Security Layer (`com.solarflow.backend.config`)**:
   - `JwtAuthenticationFilter`: Intercepta cada solicitud HTTP entrante, valida el token JWT en el encabezado `Authorization: Bearer <token>` y establece el contexto de seguridad de Spring Security.
   - `SecurityConfig`: Define políticas CORS, reglas de autorización por ruta (`/api/users/**` -> `ADMIN`, `/api/**` -> `ADMIN, MANAGER, EMPLOYEE`), y deshabilita sesiones HTTP (arquitectura _stateless_).
   - OAuth2 Google Client (`CustomOAuth2UserService`, `CustomOAuth2SuccessHandler`): Permite autenticación federada asignando el rol predeterminado `EMPLOYEE` e interactuando mediante redirección segura.

2. **Controller Layer (`com.solarflow.backend.controller`)**:
   - Expone la API RESTful. Los controladores son delgados (_thin controllers_) y delegan inmediatamente la lógica de negocio a los servicios.
   - Aplican validaciones de entrada con `@Valid` y annotations de Bean Validation.

3. **Service Layer (`com.solarflow.backend.service`)**:
   - Contiene las reglas de negocio transaccionales anotadas con `@Transactional`.
   - Garantiza la integridad de datos y coordina la persistencia entre repositorios y la emisión de eventos de negocio.

4. **Repository Layer (`com.solarflow.backend.repository`)**:
   - Interfaces `JpaRepository` con Spring Data JPA.
   - Mapeo ORM con Hibernate a tablas relacionales en PostgreSQL 17.

---

## 3. Integración de Webhooks y Automatización (n8n)

SolarFlow implementa el patrón **Transactional Outbox / Spring Application Events** para desacoplar completamente las operaciones de negocio de los sistemas de automatización externos.

```mermaid
sequenceDiagram
    autonumber
    participant Client as Frontend / User
    participant Service as Business Service (ej. SaleService)
    participant DB as PostgreSQL
    participant Publisher as ApplicationEventPublisher
    participant Listener as WebhookEventListener (@Async)
    participant n8n as n8n Webhook Endpoint

    Client->>Service: Registrar Venta (createSale)
    Service->>DB: Persistir Sale Entity
    Service->>Publisher: publishEvent(SaleCreatedEvent)
    Service->>Client: Retorna HTTP 201 Created (Transacción Committeada)
    
    Note over Listener: Se activa AFTER_COMMIT en hilo asíncrono
    Publisher->>Listener: handleSaleCreatedEvent
    Listener->>n8n: HTTP POST /webhook/sale-created (con secret header)
    n8n-->>Listener: HTTP 200 OK
```

### Características de Resiliencia:
- **`AFTER_COMMIT`**: Los webhooks solo se disparan si la transacción de base de datos se confirmó exitosamente.
- **Asincronismo (`@Async`)**: El envío HTTP a n8n no bloquea el tiempo de respuesta al usuario final.
- **Tolerancia a fallos**: Si n8n no responde o falla, la operación de negocio en SolarFlow se conserva intacta y se registra el error en los logs.

---

## 4. Arquitectura del Asistente de IA (AI Assistant)

El módulo de IA utiliza un enfoque de consulta contextual segura sobre los datos reales del ERP.

```mermaid
flowchart LR
    subgraph Client["Navegador Frontend"]
        Req["User Question"]
    end

    subgraph Backend["Spring Boot Backend"]
        AiCtrl["AiController"]
        AiSvc["AiAssistantService"]
        AiContext["AiContextService"]
        AiPrompt["AiPromptService"]
        AiClient["OpenAiClient"]
    end

    subgraph Ext["OpenAI API"]
        GPT["gpt-4o-mini"]
    end

    Req -->|POST /api/ai/chat| AiCtrl
    AiCtrl --> AiSvc
    AiSvc -->|1. Clasifica & Bloquea Escrituras/SQL| AiContext
    AiContext -->|2. Consulta JPA Repositories (Read-Only)| AiPrompt
    AiPrompt -->|3. Construye System Prompt con Contexto| AiClient
    AiClient -->|4. Request REST| GPT
    GPT -->|5. Respuesta Natural| AiClient
    AiClient --> AiCtrl
```

### Principios de Seguridad del Asistente:
- **Solo Lectura (_Strictly Read-Only_)**: Las peticiones destructivas (`delete`, `update`, `drop`) son bloqueadas preventivamente.
- **Sin SQL Dinámico**: El asistente **nunca** genera ni ejecuta código SQL. Consulta exclusivamente repositorios JPA fuertemente tipados.
- **Resguardo de API Keys**: `OPENAI_API_KEY` reside 100% en el backend.

---

## 5. Modelo de Datos e Índices

Las entidades principales (`User`, `Customer`, `Project`, `Sale`, `Product`, `Expense`, `Invoice`, `Payment`) cuentan con constraints de integridad referencial e índices optimizados en columnas de alta frecuencia de filtro:

- `idx_customer_email` (tablas `customers`)
- `idx_customer_tax_id` (tablas `customers`)
- `idx_project_status` & `idx_project_customer` (tablas `projects`)
- `idx_sale_customer` & `idx_sale_status` & `idx_sale_date` (tablas `sales`)
- `idx_product_category` (tablas `products`)
