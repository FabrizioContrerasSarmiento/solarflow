# SolarFlow — Asistente de IA Empresarial (AI Assistant)

Este documento define la arquitectura, integración, configuración, seguridad y guardarraíles del **Asistente de IA Empresarial** integrado en SolarFlow ERP.

---

## 1. Arquitectura de Integración

El asistente opera de manera aislada a través del backend en Spring Boot. La API de OpenAI **nunca** es invocada directamente desde el navegador frontend.

```
[ Frontend (Next.js 16 - /assistant) ]
                 ↓  POST /api/ai/chat (JWT Bearer Token)
[ Spring Boot AiController ]
                 ↓
[ AiAssistantService ]
    ├── Intent & Safety Guardrails (Solo lectura, rechazo de SQL / escrituras)
    ├── AiContextService (Consultas controladas a Dashboard, Proyectos, Productos, Ventas, Gastos)
    ├── AiPromptService (Ensamble de System Prompt y Contexto JSON)
    └── OpenAiClient (Llamada HTTPS POST a https://api.openai.com/v1/chat/completions)
                 ↓
[ Respuesta Natural Estructurada en Español ]
```

---

## 2. Variables de Entorno y Configuración

### Configuración en `backend/.env` y `application.properties`

```properties
# Configuración del Asistente de IA
openai.api-key=${OPENAI_API_KEY:}
openai.model=${OPENAI_MODEL:gpt-4o-mini}
openai.enabled=${OPENAI_ENABLED:true}
```

* `OPENAI_API_KEY`: API Key secreta de OpenAI. **NUNCA debe ser expuesta ni enviada al frontend**.
* `OPENAI_MODEL`: Modelo de lenguaje a utilizar (ej. `gpt-4o-mini`, `gpt-4o`).
* `OPENAI_ENABLED`: Controla si el servicio está disponible (`true` / `false`).

---

## 3. Seguridad y Guardarraíles de Negocio

1. **Solo Lectura (*Read-Only*)**:
   * El asistente no permite crear, modificar ni eliminar datos.
   * Peticiones como *"Eliminá el proyecto 10"* o *"Modificá el stock"* son rechazadas en la capa de clasificación con el mensaje:
     > *"El asistente de SolarFlow es de solo consulta y no puede ejecutar operaciones de modificación o eliminación."*

2. **Prohibición Total de SQL Arbitrario**:
   * El modelo **no genera ni ejecuta** sentencias SQL.
   * Intentos de inyección o consultas SQL (ej. `SELECT * FROM users;`) son bloqueados antes de interactuar con el LLM o la base de datos.

3. **Restricción de Alcance (*Scope Enforcement*)**:
   * Las respuestas se basan **exclusivamente** en los datos reales del ERP obtenidos por `AiContextService`.
   * Preguntas ajenas al sistema (ej. clima, deportes) son respondidas con:
     > *"No puedo responder esa consulta con la información disponible en SolarFlow."*

4. **Protección de Datos Sensibles**:
   * El contexto enviado a OpenAI excluye contraseñas, hashes, claves JWT, API keys o secretos de infraestructura.

---

## 4. Endpoint de la API REST

### `POST /api/ai/chat`
Requiere cabecera HTTP de autenticación JWT (`Authorization: Bearer <token>`).

#### Ejemplo de Request Payload:
```json
{
  "message": "¿Cuánto vendimos este mes?",
  "conversationId": "a1b2c3d4-e5f6-7890"
}
```

#### Ejemplo de Response Payload:
```json
{
  "message": "Durante este mes SolarFlow registró ventas totales por $4.850.000,00.",
  "conversationId": "a1b2c3d4-e5f6-7890",
  "intent": "MONTHLY_SALES",
  "timestamp": "2026-09-18T17:40:00Z"
}
```

---

## 5. Consultas Permitidas

| Intención (*Intent*) | Ejemplos de Preguntas Frecuentes | Datos de Contexto Consultados |
| :--- | :--- | :--- |
| `ACTIVE_PROJECTS` | *"¿Cuántos proyectos están activos?"* | Proyectos en estado `IN_PROGRESS` o `PLANNING`, avance y fechas. |
| `MONTHLY_SALES` | *"¿Cuánto vendimos este mes?"* | Total vendido en el mes en curso y desglose de ventas recientes. |
| `LOW_STOCK` | *"¿Qué productos tienen stock bajo?"* | Productos activos cuyo stock es `<= minimumStock`. |
| `MONTHLY_EXPENSES` | *"¿Cuánto gastamos este mes?"* | Total de gastos activos registrados en el mes. |
| `DELAYED_PROJECTS` | *"¿Qué proyectos están retrasados?"* | Proyectos no finalizados cuya fecha estimada fin `< fecha actual`. |
| `SALES_SUMMARY` | *"Resumí las ventas del período."* | Tendencia de ventas por período e ingresos totales. |
| `OPERATIONAL_SUMMARY` | *"Resumí la situación operativa."* | Resumen unificado de ingresos, gastos, balance, proyectos y stock. |

---

## 6. Manejo de Errores y Validaciones

* **Mensaje Vacío o > 1000 caracteres**: Retorna `HTTP 400 Bad Request`.
* **Usuario no Autenticado**: Retorna `HTTP 401 Unauthorized`.
* **Asistente Deshabilitado (`OPENAI_ENABLED=false`)**: Retorna respuesta controlada indicando que el servicio no está disponible temporalmente.
* **Límite de Peticiones OpenAI (Rate Limit - 429)**: Retorna mensaje claro sin exponer detalles de la API Key ni trazas internas.
