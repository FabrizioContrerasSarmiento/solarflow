# SolarFlow — ERP & Operations Management System

> **Plataforma web de gestión empresarial (ERP SaaS)** desarrollada para empresas del sector fotovoltaico (instalación, ingeniería, mantenimiento y venta de equipamiento de energía solar).

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Next.js](https://img.shields.io/badge/Next.js-16.3.5-black.svg)](https://nextjs.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue.svg)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

---

## 📋 Tabla de Contenidos

- [Descripción](#-descripción)
- [Problema de Negocio](#-problema-de-negocio)
- [Solución SolarFlow](#-solución-solarflow)
- [Funcionalidades Principales](#-funcionalidades-principales)
- [Arquitectura del Sistema](#-arquitectura-del-sistema)
- [Stack Tecnológico](#-stack-tecnológico)
- [Estructura del Proyecto](#-estructura-del-proyecto)
- [Requisitos Previos](#-requisitos-previos)
- [Instalación y Configuración](#-instalación-y-configuración)
- [Variables de Entorno](#-variables-de-entorno)
- [Ejecución con Docker](#-ejecución-con-docker)
- [Autenticación y Seguridad (RBAC)](#-autenticación-y-seguridad-rbac)
- [Catálogo de API REST](#-catálogo-de-api-rest)
- [Integración con n8n y Webhooks](#-integración-con-n8n-y-webhooks)
- [Asistente de Inteligencia Artificial (AI Assistant)](#-asistente-de-inteligencia-artificial-ai-assistant)
- [Testing y Calidad de Código](#-testing-y-calidad-de-código)
- [Capturas de Pantalla](#-capturas-de-pantalla)
- [Autor y Contacto](#-autor-y-contacto)

---

## 🌞 Descripción

**SolarFlow** es una solución ERP Full-Stack empresarial diseñada para centralizar, automatizar y optimizar la totalidad del flujo operativo y financiero de empresas dedicadas a la energía solar. Permite administrar clientes, presupuestos, proyectos de instalación fotovoltaica, ventas de equipamiento, control de inventario de paneles/inversores, gastos operativos y analíticas en tiempo real.

---

## 🎯 Problema de Negocio

Las empresas instaladoras de energía solar enfrentan desafíos operativos complejos:
1. **Desconexión entre Ventas e Ingeniería**: Los proyectos se inician sin visibilidad clara del presupuesto acordado ni del stock disponible.
2. **Falta de Trazabilidad Financiera**: Dificultad para asociar pagos recibidos con facturas e hitos de proyectos.
3. **Gestión de Stock Crítico**: El desabastecimiento de componentes clave (inversores, baterías, estructuras) detiene instalaciones multimillonarias.
4. **Respuesta Lenta a Clientes**: Falta de herramientas inteligentes para consultar la situación operativa en tiempo real.

---

## 🚀 Solución SolarFlow

SolarFlow resuelve estas problemáticas ofreciendo:
- **Plataforma Unificada**: Una sola suite web para CRM, Ingeniería, Operaciones y Finanzas.
- **Automatización Orientada a Eventos**: Publicación asíncrona de webhooks hacia **n8n** para notificaciones por Email/Slack/Telegram e integración con sistemas contables.
- **Asistente de IA Integrado**: Un bot empresarial alimentado por el modelo `gpt-4o-mini` de OpenAI que responde consultas operativas utilizando datos reales del sistema en lenguaje natural de forma **100% segura y Read-Only**.
- **Seguridad Rigurosa**: Autenticación doble vía JWT nativo y Google OAuth2 con control de acceso basado en roles (`ADMIN`, `MANAGER`, `EMPLOYEE`).

---

## ⚡ Funcionalidades Principales

| Módulo | Capacidades Clave |
| :--- | :--- |
| 👥 **CRM & Clientes** | Gestión de clientes corporativos y residenciales, CUIT/TaxID, historial de proyectos y estados de cuenta. |
| 🏗️ **Proyectos Solar** | Seguimiento de proyectos (Planificación, En Progreso, Completado, Pausado), cálculo de avance %, fechas estimadas y asignación de responsables. |
| 🛒 **Ventas & Presupuestos** | Registro de ventas, vinculación con proyectos y clientes, emisión de comprobantes. |
| 📦 **Inventario** | Control de stock de paneles, inversores, baterías y cableado; alertas automáticas por **Bajo Stock** (`LOW_STOCK`). |
| 💳 **Finanzas & Gastos** | Registro de ingresos, gastos categorizados, balance neto, emisión de facturas e imputación de pagos. |
| 📊 **Dashboard Ejecutivo** | Gráficos e indicadores en tiempo real de ingresos mensuales, proyectos activos, balance financiero y alertas. |
| 🤖 **Asistente IA** | Chatbot empresarial integrado para consultar proyectos retrasados, stock crítico, ventas y gastos del período. |
| 🔔 **Webhooks / n8n** | Publicación de eventos de negocio (`CUSTOMER_CREATED`, `SALE_CREATED`, `PROJECT_CREATED`, `PROJECT_COMPLETED`, `PAYMENT_REGISTERED`, `LOW_STOCK`). |

---

## 🏗️ Arquitectura del Sistema

```text
Next.js 16 (React 19 + Tailwind CSS)
       │
       │ REST API (JSON / JWT Bearer)
       ▼
Spring Boot 3.4 (Java 21 / Spring Security / JPA)
       ├── Spring ApplicationEventPublisher (AFTER_COMMIT) ──> WebhookEventListener (@Async) ──> n8n Automation Engine
       ├── AiAssistantService (Safety Guardrails & Context Extraction) ──> OpenAiClient ──> OpenAI API (gpt-4o-mini)
       └── Hibernate ORM ──> PostgreSQL 17 (Docker Container)
```

Para consultar el documento detallado de arquitectura, esquemas de secuencia y diagramas Mermaid, revisá [docs/architecture.md](docs/architecture.md).

---

## 🛠️ Stack Tecnológico

### Frontend
- **Framework**: Next.js 16.3 (App Router)
- **UI & Estilos**: React 19, Tailwind CSS 4, Lucide Icons
- **Lenguaje**: TypeScript 5

### Backend
- **Lenguaje**: Java 21 LTS
- **Framework**: Spring Boot 3.4.1
- **Seguridad**: Spring Security 6, JWT (`jjwt 0.12.6`), OAuth2 Client (Google Login)
- **Persistencia**: Spring Data JPA, Hibernate ORM
- **Build Tool**: Apache Maven

### Base de Datos & Infraestructura
- **Motor BD**: PostgreSQL 17
- **Contenedores**: Docker & Docker Compose
- **Integraciones**: OpenAI API (`gpt-4o-mini`), n8n Webhooks

---

## 📁 Estructura del Proyecto

```text
solarflow/
├── backend/                        # Código Fuente Backend (Spring Boot)
│   ├── src/main/java/com/solarflow/backend/
│   │   ├── ai/                     # Módulo Asistente de IA (Client, Service, Controller, DTOs)
│   │   ├── config/                 # Configuración de Seguridad, JWT, CORS, OAuth2
│   │   ├── controller/             # Endpoints REST (/api/*)
│   │   ├── dto/                    # Data Transfer Objects
│   │   ├── entity/                 # Entidades JPA (User, Customer, Project, Sale, Product, etc.)
│   │   ├── repository/             # Repositorios Spring Data JPA
│   │   ├── service/                # Lógica de Negocio Transaccional
│   │   └── webhook/                # Módulo de Webhooks & Eventos para n8n
│   ├── src/test/java/              # Pruebas Unitarias e Integración (97 tests)
│   ├── .env.example                # Plantilla de variables de entorno backend
│   └── pom.xml                     # Configuración de dependencias Maven
├── frontend/                       # Código Fuente Frontend (Next.js)
│   ├── src/
│   │   ├── app/                    # Rutas de App Router (dashboard, customers, projects, assistant, etc.)
│   │   ├── components/             # Componentes de UI reutilizables (Sidebar, AppShell, Tables, Badges)
│   │   ├── contexts/               # Contextos de React (AuthContext)
│   │   └── services/               # Clientes API HTTP (auth, customers, projects, ai, etc.)
│   └── package.json                # Dependencias y scripts de Node.js
├── docs/                           # Documentación Técnica
│   ├── architecture.md             # Arquitectura detallada y Diagramas Mermaid
│   ├── ai-assistant.md             # Especificación técnica del Asistente de IA
│   └── n8n-webhooks.md             # Catálogo de eventos y payloads de webhooks
├── docker-compose.yml              # Configuración de PostgreSQL en Docker
├── start-solarflow.ps1             # Script de automatización de arranque para Windows
└── README.md                       # Documentación Principal del Proyecto
```

---

## 💻 Requisitos Previos

- **Java JDK**: Versión 21 o superior.
- **Node.js**: Versión 20 o superior (con npm).
- **Docker & Docker Desktop**: Instalado y en ejecución (para la base de datos PostgreSQL).
- **Git**: Para clonar y administrar versiones.

---

## ⚙️ Instalación y Configuración

### 1. Clonar el Repositorio
```bash
git clone https://github.com/tu-usuario/solarflow.git
cd solarflow
```

### 2. Configurar Variables de Entorno

Copiá el archivo `.env.example` en `backend/.env`:
```bash
cp backend/.env.example backend/.env
```

Configurá las claves según tus servicios (opcional para OpenAI y n8n):
```env
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
N8N_WEBHOOK_BASE_URL=http://localhost:5678/webhook
N8N_WEBHOOK_SECRET=solarflow-secret-key
N8N_WEBHOOK_ENABLED=true
OPENAI_API_KEY=your_openai_api_key
OPENAI_MODEL=gpt-4o-mini
OPENAI_ENABLED=true
```

---

## 🐳 Ejecución con Docker

Iniciá el contenedor de PostgreSQL 17:
```bash
docker compose up -d
```

Verificá que el contenedor esté corriendo en el puerto `5432`:
```bash
docker ps
```

---

## 🚀 Ejecución Local

### Opción A: Mediante Script de Automatización (PowerShell en Windows)
```powershell
.\start-solarflow.ps1
```

### Opción B: Ejecución Manual

1. **Iniciar Backend (Spring Boot)**:
   ```bash
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
   *El backend estará disponible en `http://localhost:8080`.*

2. **Iniciar Frontend (Next.js)**:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   *El frontend estará disponible en `http://localhost:3000`.*

---

## 🔐 Autenticación y Seguridad (RBAC)

SolarFlow implementa **Control de Acceso Basado en Roles (RBAC)** en la capa del backend mediante `@PreAuthorize` y Spring Security.

| Rol | Permisos |
| :--- | :--- |
| **`ADMIN`** | Acceso total al sistema, creación y gestión de usuarios (`/api/users`), finanzas, proyectos, configuración y webhooks. |
| **`MANAGER`** | Gestión de proyectos, clientes, inventario, ventas y consulta de finanzas y asistente de IA. |
| **`EMPLOYEE`** | Lectura y actualización básica de proyectos, registro de clientes, ventas y consulta al asistente de IA. |

### Credenciales de Prueba (Bootstrap Automático)
Al iniciar el backend por primera vez, el sistema inicializa automáticamente un usuario administrador predeterminado si no existen usuarios:
- **Email**: `admin@solarflow.com`
- **Contraseña**: `admin123`

---

## 📡 Catálogo de API REST

| Método | Endpoint | Descripción | Rol Requerido |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Autenticación de usuario y emisión de JWT | Público |
| `GET` | `/api/health` | Chequeo de estado del sistema | Público |
| `GET/POST` | `/api/users` | Listar / Crear usuarios | `ADMIN` |
| `GET/POST` | `/api/customers` | Listar / Crear clientes | `ADMIN`, `MANAGER`, `EMPLOYEE` |
| `GET/POST` | `/api/projects` | Listar / Crear proyectos | `ADMIN`, `MANAGER`, `EMPLOYEE` |
| `GET/POST` | `/api/sales` | Listar / Registrar ventas | `ADMIN`, `MANAGER`, `EMPLOYEE` |
| `GET/POST` | `/api/inventory/products` | Gestión de catálogo de productos | `ADMIN`, `MANAGER` |
| `GET/POST` | `/api/expenses` | Gestión de gastos operativos | `ADMIN`, `MANAGER` |
| `GET` | `/api/dashboard` | Métricas y resúmenes ejecutivos | `ADMIN`, `MANAGER`, `EMPLOYEE` |
| `POST` | `/api/ai/chat` | Interacción con Asistente de IA | `ADMIN`, `MANAGER`, `EMPLOYEE` |

---

## 🔔 Integración con n8n y Webhooks

SolarFlow emite eventos de negocio asíncronos en formato JSON estandarizado (_Standard Payload Envelope_) hacia plataformas de automatización como **n8n**:

- `CUSTOMER_CREATED`: Dispara email de bienvenida.
- `SALE_CREATED`: Notifica venta a Slack/Discord.
- `PROJECT_CREATED`: Crea carpeta de proyecto en la nube.
- `PROJECT_COMPLETED`: Envía encuesta CSAT de satisfacción.
- `PAYMENT_REGISTERED`: Emite comprobante de pago.
- `LOW_STOCK`: Alerta stock crítico en compras.

Para consultar la guía completa de payload e integración n8n, revisá [docs/n8n-webhooks.md](docs/n8n-webhooks.md).

---

## 🤖 Asistente de Inteligencia Artificial (AI Assistant)

El módulo **AI Assistant** permite responder preguntas complejas sobre la situación de la empresa en lenguaje natural:
- _"¿Cuántos proyectos están activos?"_
- _"¿Cuánto vendimos este mes?"_
- _"¿Qué productos tienen stock bajo?"_
- _"Resumí la situación operativa."_

### Guardarraíles de Seguridad de IA:
1. **100% Read-Only**: Rechazo inmediato de comandos de borrado o modificación.
2. **Sin SQL Dinámico**: Consulta datos mediante repositorios Spring Data JPA fuertemente tipados.
3. **Resguardo de Secretos**: La API Key nunca se envía al cliente frontend.

Para consultar la especificación técnica completa del asistente, revisá [docs/ai-assistant.md](docs/ai-assistant.md).

---

## 🧪 Testing y Calidad de Código

El proyecto cuenta con suites automatizadas integrales de pruebas tanto en backend como frontend.

### Ejecución de Pruebas Backend (JUnit 5 + Spring Security Test)
```bash
cd backend
.\mvnw.cmd clean test
```
*Resultado*: **97 tests superados, 0 fallos, 0 errores (BUILD SUCCESS)**.

### Ejecución de Linter Frontend (ESLint)
```bash
cd frontend
npm run lint
```
*Resultado*: **0 errores, 0 warnings**.

### Build de Producción Frontend (Next.js Production Compilation)
```bash
cd frontend
npm run build
```
*Resultado*: **Compilación estática exitosa (Exit code 0)**.

---

## 🖼️ Capturas de Pantalla

*(Las capturas de pantalla de la interfaz de usuario se encuentran disponibles en la documentación técnica del proyecto)*

- **Pantalla de Inicio de Sesión (`/login`)**: Autenticación JWT y Google OAuth2.
- **Panel Principal (`/dashboard`)**: Métricas operativas, ventas mensuales e indicadores clave.
- **Gestión de Proyectos (`/projects`)**: Estado de avance de instalaciones solares.
- **Asistente de IA (`/assistant`)**: Chatbot empresarial con datos del ERP en tiempo real.

---

## 👤 Autor y Contacto

**Fabrizio Contreras Sarmiento**  
*Full-Stack Engineer & Software Architect*  
- **GitHub**: [FabrizioContrerasSarmiento](https://github.com/FabrizioContrerasSarmiento)  
- **Proyecto**: SolarFlow ERP  
