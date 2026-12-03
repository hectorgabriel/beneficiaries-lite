# beneficiaries-lite

Microservicio para registrar y consultar los beneficiarios (cuentas destino) a los que un cliente puede hacer transferencias.

## Prerrequisitos

- JDK 17 o superior, con `JAVA_HOME` configurado
- No hace falta instalar Maven (se incluye `mvnw`) ni una base de datos (usa H2 en memoria)

## Comandos

| Acción | Comando |
|---|---|
| Ejecutar en modo desarrollo | `./mvnw quarkus:dev` |
| Compilar y ejecutar todas las pruebas | `./mvnw clean verify` |
| Ejecutar el paquete generado | `java -jar target/quarkus-app/quarkus-run.jar` |

Con la aplicación en ejecución:

- API: http://localhost:8080/api/v1/beneficiaries
- Swagger UI: http://localhost:8080/q/swagger-ui
- Health check: http://localhost:8080/q/health

El reporte de cobertura queda en `target/jacoco-report/index.html`. Solo mide las pruebas `@QuarkusTest`, no las unitarias.

### Docker (opcional)

```bash
./mvnw clean package
docker build -f src/main/docker/Dockerfile.jvm -t beneficiaries-lite .
docker run --rm -p 8080:8080 beneficiaries-lite
```

## Configuración

Todo está en `application.properties` y se puede cambiar con variables de entorno:

| Variable | Valor predeterminado |
|---|---|
| `HTTP_PORT` | `8080` |
| `DB_URL` | `jdbc:h2:mem:beneficiaries;DB_CLOSE_DELAY=-1` |
| `DB_USERNAME` | `sa` (usuario predeterminado de H2) |
| `DB_PASSWORD` | vacío |
| `LOG_LEVEL` | `INFO` |

Los datos se pierden al detener la aplicación.

## Ejemplos

También están en `beneficiaries.http`.

Registrar un beneficiario:

```bash
curl -i -X POST http://localhost:8080/api/v1/beneficiaries \
  -H 'Content-Type: application/json' \
  -d '{
    "customerId": "12345678",
    "alias": "Proveedor papelería",
    "holderName": "Papelería La Estrella SA de CV",
    "clabe": "032180000118359719",
    "maxAmount": 50000.00,
    "email": "pagos@laestrella.mx"
  }'
```

Listar los beneficiarios activos de un cliente:

```bash
curl -i 'http://localhost:8080/api/v1/beneficiaries?customerId=12345678'
```

Consultar un beneficiario:

```bash
curl -i http://localhost:8080/api/v1/beneficiaries/1
```

Desactivar un beneficiario:

```bash
curl -i -X PATCH http://localhost:8080/api/v1/beneficiaries/1/deactivate
```

## Errores

Todos usan la misma estructura. El código es `BEN-` más el estado HTTP:

```json
{
  "code": "BEN-400",
  "message": "Datos de entrada inválidos",
  "timestamp": "2026-11-20T10:30:00",
  "details": [
    { "field": "clabe", "message": "debe tener exactamente 18 dígitos" }
  ]
}
```

| Estado | Cuándo |
|---|---|
| 400 | Datos inválidos, JSON mal formado o CLABE con dígito verificador erróneo |
| 404 | El beneficiario o la ruta no existe |
| 409 | CLABE duplicada para el cliente, o beneficiario ya inactivo |
| 422 | El cliente ya tiene 10 beneficiarios activos |
| 500 | Error inesperado; el detalle solo se escribe en el log |

## Arquitectura

Hexagonal (puertos y adaptadores). Las dependencias apuntan hacia el dominio:

```
infrastructure (REST, JPA, errores) → application (casos de uso, puertos) → domain
```

- `domain` no depende de Quarkus, JPA ni Jakarta.
- `application` no depende de `infrastructure`. Solo usa anotaciones estándar de Jakarta (CDI, transacciones y validación), además de Lombok y el logger.
- Hay tres modelos separados: los DTO, `Beneficiary` (dominio) y `BeneficiaryEntity` (persistencia).

Se agregaron dos paquetes a la estructura propuesta: `domain.exception`, para los errores de negocio, y `domain.service`, para validar y enmascarar la CLABE.

## Decisiones técnicas

- **Quarkus 3.40 (LTS)**, compilado para Java 17.
- **`quarkus-rest-jackson`** en lugar de `quarkus-resteasy-reactive-jackson`: es la misma extensión con su nombre actual. El nombre anterior ya no se publica para esta versión.
- **Hibernate ORM con `EntityManager`**, sin Panache, porque las consultas son pocas y sencillas.
- **Restricción única (`customer_id`, `clabe`) en la base de datos**, además de la consulta previa. Así, dos altas simultáneas no pueden duplicar la CLABE.
- **`Clock` inyectado** para poder fijar la fecha en las pruebas.
- **Logs sin datos sensibles:** la CLABE se enmascara y se desactivó el logger `org.hibernate.orm.jdbc.error`, que escribía la CLABE completa al violarse la restricción única.

## Supuestos

- Una CLABE desactivada sigue contando como registrada: volver a darla de alta para el mismo cliente responde 409.
- Las reglas se evalúan en este orden: formato, dígito verificador, duplicado y límite de 10.
- Una CLABE con formato incorrecto se informa en `details`; si solo falla el dígito verificador, el mensaje es "CLABE inválida".
- `deactivate` responde 200 con el beneficiario actualizado.
- `customerId` es obligatorio al listar. Un cliente sin beneficiarios recibe una lista vacía.
- `maxAmount` admite hasta 15 enteros.
- Las fechas usan la zona horaria del servidor.

## Limitaciones conocidas

- El límite de 10 se comprueba antes de insertar. Dos altas simultáneas de CLABEs distintas, con 9 beneficiarios activos, podrían superarlo. En producción se resolvería bloqueando el registro del cliente durante el alta.
- No incluye autenticación ni autorización, porque la prueba no las pide.
