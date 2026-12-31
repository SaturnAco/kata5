# Kata 5: balanceo de carga dinámico con NGINX y Consul

Ingeniería de Software 2 (ULPGC) · HOUYAME LIAZIDI DAOUDI

## Objetivo

Usar NGINX como punto de entrada a dos grupos de réplicas descubiertas mediante registros DNS SRV de Consul, y observar la baja y el alta de réplicas sin recargar NGINX.

## Vídeo explicativo

https://youtu.be/h-GcUBZIBD8

## Dependencias

- JDK 27 (compilación para Java 25) y Maven
- Docker Desktop
- Imágenes `hashicorp/consul:2.1.0` y `nginx:stable`
- Javalin 7.2.4 y Gson 2.14.0

## Compilar y ejecutar (Windows)

1. Abrir el proyecto en IntelliJ IDEA y ejecutar `package` en `fibonacci-service`.
2. Arrancar Consul, NGINX y las réplicas:

```
cd load-balancer
powershell -ExecutionPolicy Bypass -File .\start.ps1
```

3. Ejecutar `kata5.Main` de `fibonacci-client`.
4. Al terminar: cerrar las ventanas de las réplicas y ejecutar `docker compose down`.

## Topología

NGINX y Consul se ejecutan en contenedores. Las réplicas se ejecutan en el equipo y se anuncian como `host.docker.internal`. NGINX consulta el DNS de Consul (puerto 8600, caché de 5 s). Consul comprueba `/health` cada 5 s.

| Ruta pública (puerto 8080) | Upstream | Servicio en Consul | Réplicas |
|---|---|---|---|
| `/api/v1/fibonacci/?n=` | `fibonacci_1` | `fibonacci_service_v1` | puertos 8081, 8082 |
| `/api/v2/fibonacci/?n=` | `fibonacci_2` | `fibonacci_service_v2` | puertos 8083, 8084 |

Consul: `http://localhost:8500`.

## Comprobaciones

```
curl.exe -i "http://localhost:8080/api/v1/fibonacci/?n=10"
curl.exe -i "http://localhost:8080/api/v2/fibonacci/?n=10"
```

- Reparto: la cabecera `X-Node` alterna entre las réplicas del grupo.
- Baja: cerrar la ventana de una réplica y esperar unos 15 s.
- Alta, desde `load-balancer`:

```
powershell -ExecutionPolicy Bypass -File .\replica.ps1 v1-c 8085 fibonacci_service_v1
```

## Estructura

- `fibonacci-service`: `Main` (argumentos) y `Webservice` (rutas, Fibonacci y registro en Consul).
- `fibonacci-client`: cliente que llama a las dos rutas y muestra qué réplica responde.
- `load-balancer`: `compose.yaml`, `webservice.conf`, `start.ps1` y `replica.ps1`.

## Flujo Git

Trabajo en `develop` e integración en `main` con merge `--no-ff`.

## Repeticiones

| Repetición | Identificadores de réplica |
|---|---|
| 1 | `f1`, `f2`, `g1`, `g2`; alta de `f3` |
| 2 | Repositorio clonado |
| 3 | Versión final, grabada en vídeo |
