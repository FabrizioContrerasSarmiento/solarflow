# SolarFlow — Integración de Webhooks con n8n

Este documento define la arquitectura, especificación técnica, formato de payload, autenticación y manejo de errores para la integración de eventos de SolarFlow con **n8n** (o cualquier motor de automatización externo).

---

## 1. Arquitectura General

SolarFlow utiliza una arquitectura orientada a eventos (_Event-Driven Architecture_) totalmente desacoplada del motor de automatización:

```
[ SolarFlow Business Service ]
             ↓ (Guarda en PostgreSQL)
[ ApplicationEventPublisher ] (Spring Events)
             ↓ (@TransactionalEventListener AFTER_COMMIT)
[ WebhookEventListener ] (Ejecución Asíncrona @Async)
             ↓ (HTTP POST con X-SolarFlow-Webhook-Secret)
[ RestTemplate / HTTP Client ]
             ↓
[ n8n Webhook Endpoint ]
             ↓
[ Workflows de Automatización ]
```

### Principios de Diseño:

- **Garantía Transaccional**: Los eventos solo se publican **después** de que la transacción de base de datos se haya confirmado (`AFTER_COMMIT`).
- **Resiliencia**: Si el servidor n8n está caído, lento o responde con error (4xx/5xx), la operación de negocio en SolarFlow **nunca se revierte ni falla**.
- **Desacoplamiento Total**: Los servicios de negocio de SolarFlow no conocen los detalles ni URLs específicas de n8n.
- **Idempotencia**: Cada payload incluye un `eventId` (UUID único) para que n8n detecte y descarte eventos duplicados.

---

## 2. Configuración y Autenticación

### Variables de Entorno (`.env` / `application.properties`)

- `N8N_WEBHOOK_BASE_URL`: URL base del servidor/webhook de n8n (ej. `http://localhost:5678/webhook`).
- `N8N_WEBHOOK_SECRET`: Clave secreta compartida para autenticar las peticiones entrantes en n8n.
- `N8N_WEBHOOK_ENABLED`: Habilita (`true`) o deshabilita (`false`) el envío de webhooks.

### Headers HTTP Enviados por SolarFlow

Cada petición HTTP POST enviada desde SolarFlow incluye los siguientes encabezados:

```http
POST /webhook/customer-created HTTP/1.1
Host: localhost:5678
Content-Type: application/json
X-SolarFlow-Webhook-Secret: <N8N_WEBHOOK_SECRET>
```

---

## 3. Estructura Estándar del Payload Envelope

Todos los webhooks de SolarFlow utilizan un formato envolvente (_Standard Payload Envelope_) consistente:

```json
{
  "event": "NOMBRE_DEL_EVENTO",
  "eventId": "c8f9b6a1-2d7e-4f1a-8c3b-5e9d7a2b4c6e",
  "timestamp": "2026-09-18T12:00:00Z",
  "source": "solarflow",
  "version": "1",
  "data": {
    ...
  }
}
```

- `event`: Código identificador del evento de negocio.
- `eventId`: UUID único de versión v4 generado para este evento específico.
- `timestamp`: Fecha y hora exactas en formato ISO 8601 UTC.
- `source`: Identificador del sistema emisor (`solarflow`).
- `version`: Versión del esquema del payload (`1`).
- `data`: Objeto con la información de negocio relevante del evento.

---

## 4. Catálogo de Eventos

### 4.1. CUSTOMER_CREATED

- **Propósito**: Notificar cuando un nuevo cliente es registrado exitosamente en el ERP.
- **Método HTTP**: `POST`
- **URL Relativa**: `/customer-created`
- **Payload Ejemplo**:

```json
{
  "event": "CUSTOMER_CREATED",
  "eventId": "a1b2c3d4-e5f6-7890-1234-56789abcdef0",
  "timestamp": "2026-09-18T12:05:00Z",
  "source": "solarflow",
  "version": "1",
  "data": {
    "customerId": 101,
    "name": "Empresa Solar del Sur S.A.",
    "email": "contacto@solardelsur.com",
    "phone": "+54 9 11 5555 4444",
    "taxId": "30-71234567-8",
    "status": "ACTIVE"
  }
}
```

- **Ejemplo de Workflow en n8n**: Enviar un correo electrónico de bienvenida al cliente e iniciar un lead en el CRM externo.

---

### 4.2. SALE_CREATED

- **Propósito**: Notificar cuando se registra una nueva venta en el sistema.
- **Método HTTP**: `POST`
- **URL Relativa**: `/sale-created`
- **Payload Ejemplo**:

```json
{
  "event": "SALE_CREATED",
  "eventId": "b2c3d4e5-f6a7-8901-2345-6789abcdef01",
  "timestamp": "2026-09-18T12:10:00Z",
  "source": "solarflow",
  "version": "1",
  "data": {
    "saleId": 45,
    "customerId": 101,
    "projectId": 12,
    "amount": 15000.0,
    "saleDate": "2026-09-18",
    "status": "COMPLETED"
  }
}
```

- **Ejemplo de Workflow en n8n**: Notificar al equipo comercial por Slack/Discord y generar la factura proforma automáticamente.

---

### 4.3. PROJECT_CREATED

- **Propósito**: Notificar la creación de un nuevo proyecto fotovoltaico.
- **Método HTTP**: `POST`
- **URL Relativa**: `/project-created`
- **Payload Ejemplo**:

```json
{
  "event": "PROJECT_CREATED",
  "eventId": "c3d4e5f6-a7b8-9012-3456-789abcdef012",
  "timestamp": "2026-09-18T12:15:00Z",
  "source": "solarflow",
  "version": "1",
  "data": {
    "projectId": 12,
    "customerId": 101,
    "name": "Instalación Solar Planta Industrial 100kW",
    "status": "PLANNING",
    "progress": 0,
    "address": "Av. Industrial 500, Parque Industrial",
    "createdAt": "2026-09-18T12:15:00"
  }
}
```

- **Ejemplo de Workflow en n8n**: Asignar carpeta en Google Drive/OneDrive y notificar al ingeniero de proyecto asignado.

---

### 4.4. PROJECT_COMPLETED

- **Propósito**: Notificar cuando un proyecto cambia formalmente su estado a `COMPLETED` (avance al 100%).
- **Método HTTP**: `POST`
- **URL Relativa**: `/project-completed`
- **Payload Ejemplo**:

```json
{
  "event": "PROJECT_COMPLETED",
  "eventId": "d4e5f6a7-b8c9-0123-4567-89abcdef0123",
  "timestamp": "2026-09-18T12:20:00Z",
  "source": "solarflow",
  "version": "1",
  "data": {
    "projectId": 12,
    "customerId": 101,
    "name": "Instalación Solar Planta Industrial 100kW",
    "completedAt": "2026-09-18T12:20:00Z",
    "status": "COMPLETED"
  }
}
```

- **Ejemplo de Workflow en n8n**: Enviar encuesta de satisfacción CSAT al cliente y emitir el certificado de garantía.

---

### 4.5. PAYMENT_REGISTERED

- **Propósito**: Notificar la recepción de un pago imputado a una factura.
- **Método HTTP**: `POST`
- **URL Relativa**: `/payment-registered`
- **Payload Ejemplo**:

```json
{
  "event": "PAYMENT_REGISTERED",
  "eventId": "e5f6a7b8-c9d0-1234-5678-9abcdef01234",
  "timestamp": "2026-09-18T12:25:00Z",
  "source": "solarflow",
  "version": "1",
  "data": {
    "paymentId": 88,
    "invoiceId": 34,
    "amount": 5000.0,
    "paymentDate": "2026-09-18",
    "status": "COMPLETED"
  }
}
```

- **Ejemplo de Workflow en n8n**: Enviar comprobante de pago por email/WhatsApp y sincronizar con sistema contable externo.

---

### 4.6. LOW_STOCK

- **Propósito**: Notificar cuando el stock de un producto transiciona a un nivel menor o igual al stock mínimo configurado.
- **Método HTTP**: `POST`
- **URL Relativa**: `/low-stock`
- **Payload Ejemplo**:

```json
{
  "event": "LOW_STOCK",
  "eventId": "f6a7b8c9-d0e1-2345-6789-abcdef012345",
  "timestamp": "2026-09-18T12:30:00Z",
  "source": "solarflow",
  "version": "1",
  "data": {
    "productId": 5,
    "productName": "Inversor Solar 5kW Monofásico",
    "currentStock": 2,
    "minimumStock": 5,
    "categoryId": 2
  }
}
```

- **Ejemplo de Workflow en n8n**: Generar automáticamente una solicitud de compra o alerta urgente en Telegram/Slack al departamento de compras.

---

## 5. Respuestas Esperadas y Códigos de Estado

| Código HTTP               | Significado                                       | Acción en SolarFlow                                           |
| :------------------------ | :------------------------------------------------ | :------------------------------------------------------------ |
| **200 / 201 / 202**       | Evento recibido y procesado correctamente por n8n | Log de confirmación registrado en SolarFlow.                  |
| **400 / 401 / 403**       | Error de autenticación o formato inválido en n8n  | Log de advertencia (`WARN`). Operación de negocio conservada. |
| **500 / 502 / 503 / 504** | Error del servidor o timeout en n8n               | Log de error (`ERROR`). Operación de negocio conservada.      |

---

## 6. Guía de Idempotencia para Consumidores (n8n)

Se recomienda encarecidamente a los flujos de n8n implementar un nodo de verificación de idempotencia basado en `eventId`:

1. Al recibir un webhook, consultar una base de datos/Redis o memoria n8n para la clave `eventId`.
2. Si el `eventId` ya existe, descartar la ejecución.
3. Si el `eventId` no existe, registrar el `eventId` y ejecutar el workflow.
