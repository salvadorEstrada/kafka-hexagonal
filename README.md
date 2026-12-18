# Kafka Hexagonal

Proyecto de microservicios con Spring Boot y arquitectura hexagonal. Los servicios se ejecutan en contenedores Docker y se comunican mediante HTTP y eventos Kafka.

## Arquitectura

```text
kafka-hexagonal/
├── config-service/       # Configuración centralizada para los servicios
├── gateway-service/      # Entrada HTTP para Products y Orders
├── product-service/      # Catálogo y creación de productos
├── inventory-service/    # Inventario y reservas de stock
├── orders-service/       # Creación y consulta de órdenes
├── payments-service/     # Procesamiento de pagos con Stripe
├── docker-compose.yml    # Aplicaciones e infraestructura local
├── .env.example          # Plantilla de variables de entorno
└── .gitignore            # Excluye secretos y archivos locales
```

Infraestructura incluida en Compose:

- Kafka (tres brokers) y ZooKeeper.
- MySQL para Products.
- PostgreSQL para Inventory y Payments.
- MongoDB con replica set para Orders.

Flujo principal de ejemplo: Products guarda el producto y publica `product-events`; Inventory consume el evento e inicializa el stock. Orders consulta Products y coordina las reservas de inventario y los pagos a través de eventos.

## Requisitos

- Docker Desktop con Docker Compose v2.
- Acceso a Internet para descargar imágenes y dependencias durante el primer build.
- Java 25 y Maven solo si deseas compilar o ejecutar los servicios fuera de Docker.
- Una clave secreta de Stripe en modo de prueba para probar Payments.

## Configuración local

Compose lee `.env` desde la raíz; `.env.example` es solo una plantilla y no se carga automáticamente. En PowerShell:

```powershell
Copy-Item .env.example .env
```

Edita `.env` antes de iniciar el proyecto:

1. Reemplaza las contraseñas de ejemplo por valores locales propios.
2. Establece `MONGO_KEYFILE_SECRET` como una cadena Base64 válida para el replica set. Puedes generarla con `openssl rand -base64 756`.
3. Para probar pagos, asigna a `STRIPE_SECRET_KEY` una clave secreta **de prueba** obtenida desde Stripe. No uses una clave real de producción ni la publiques.

No subas `.env` a GitHub. La regla raíz de `.gitignore` lo excluye; versiona `.env.example` únicamente con valores ficticios.

## Iniciar los servicios

Desde la raíz del proyecto:

```powershell
docker compose up --build -d
```

La primera ejecución compila las imágenes y puede tardar varios minutos. Revisa el estado:

```powershell
docker compose ps
```

Para seguir los logs de Products e Inventory:

```powershell
docker compose logs -f msvc-products msvc-inventory
```

Detener y eliminar los contenedores:

```powershell
docker compose down
```

El Compose actual no declara volúmenes persistentes para las bases de datos; al eliminar contenedores, los datos locales pueden perderse.

## Puertos locales

| Servicio | URL/puerto local |
|---|---|
| Gateway | `http://localhost:8088` |
| Products (directo) | `http://localhost:8095` |
| Inventory | `http://localhost:8092` |
| Orders | `http://localhost:8093` |
| Payments | `http://localhost:8094` |
| Config Server | `http://localhost:8889` |
| Kafka brokers (clientes desde el host) | `localhost:9092`, `localhost:9093`, `localhost:9094` |
| MySQL (Products) | `localhost:3306` |
| PostgreSQL (Inventory) | `localhost:5431` |
| PostgreSQL (Payments) | `localhost:5433` |
| MongoDB (Orders) | `localhost:27017` por defecto |

Entre contenedores, las aplicaciones usan nombres DNS de Compose y puertos internos; por ejemplo, Kafka se alcanza mediante `kafka-1:29092`, `kafka-2:29092` y `kafka-3:29092`.

## Probar la API

El Gateway enruta Products y Orders. En PowerShell, crea un producto:

```powershell
$product = @{
  sku = "SKUDEMO01"
  name = "Producto de prueba"
  description = "Producto para validar el flujo"
  priceAmount = 10.00
  priceCurrency = "USD"
  initialStock = 10
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8088/v1/products" `
  -ContentType "application/json" `
  -Body $product
```

Products publica el evento `product-events`; Inventory lo consume para crear el inventario inicial. Puedes verificar la entrega en los logs:

```powershell
docker compose logs --since 5m msvc-products msvc-inventory
```

Consultar el producto por SKU:

```powershell
Invoke-RestMethod -Uri "http://localhost:8088/v1/products/sku/SKUDEMO01"
```

Crear una orden (el SKU debe existir; acepta de 8 a 12 caracteres alfanuméricos en mayúsculas):

```powershell
$order = @{
  customerId = "customer-001"
  orderItems = @(
    @{
      sku = "SKUDEMO01"
      quantity = 1
    }
  )
} | ConvertTo-Json -Depth 5

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8088/api/v1/orders" `
  -ContentType "application/json" `
  -Body $order
```

La creación de órdenes es asíncrona; la API responde `202 Accepted`. La respuesta incluye la orden pendiente y su identificador/URL de consulta.

## Configuración centralizada

Las configuraciones de Spring Cloud Config están en `config-service/src/main/resources/configurations/`. Por ejemplo, la configuración de Products se publica en:

```text
http://localhost:8889/msvc-products/default
```

Los clientes dentro de Docker importan la configuración desde `http://config-service:8888`. Los brokers deben anunciar direcciones alcanzables desde los contenedores; no uses `localhost` como dirección Kafka desde otro contenedor.

## Solución de problemas

- **Compose indica que falta `.env`:** copia `.env.example` como `.env` y revisa que estén definidas las variables requeridas.
- **Products no obtiene metadatos de `product-events`:** revisa la configuración efectiva de `spring.kafka.bootstrap-servers` y los logs. Desde un contenedor, las direcciones deben usar `kafka-1:29092,kafka-2:29092,kafka-3:29092`, no `localhost`.
- **El Config Server entrega una configuración anterior:** confirma que el archivo correspondiente esté actualizado y recrea el servicio Config Server y el cliente afectado después del cambio.
- **Un servicio aún no está listo:** `depends_on` puede esperar a que un contenedor arranque, pero no siempre a que Kafka esté listo para aceptar solicitudes. Consulta `docker compose ps` y los logs antes de reintentar.
- **Payments no inicia o no puede procesar pagos:** valida que `STRIPE_SECRET_KEY` esté definida en `.env` y que sea una clave de prueba válida.

## Compilar y probar servicios localmente

Cada microservicio es un proyecto Maven independiente. Con Java 25 instalado, entra al directorio del servicio y ejecuta:

```powershell
.\mvnw.cmd test
```

Por ejemplo:

```powershell
cd product-service
.\mvnw.cmd test
```

Para ejecutar un servicio fuera de Compose también debes proporcionarle las direcciones accesibles desde ese entorno para sus dependencias (bases de datos, Config Server y Kafka).
