# EFT Francisco Henríquez - Frontend

Frontend desarrollado para la Evaluación Final Transversal de la asignatura **Seguridad y Calidad en el Desarrollo**.

El proyecto implementa la capa web de una plataforma de adopción de mascotas, utilizando **Java 17**, **Spring Boot 4.0.5**, **Thymeleaf**, **Spring Security** y consumo del backend mediante servicios HTTP. También incluye protección CSRF, configuración de cabeceras de seguridad, pruebas unitarias, cobertura con **JaCoCo**, análisis de dependencias con **OWASP Dependency-Check** y despliegue mediante **Docker Compose**.

## Tecnologías utilizadas

- Java 17
- Spring Boot 4.0.5
- Spring Security
- Thymeleaf
- Thymeleaf Extras Spring Security
- Maven Wrapper
- JaCoCo
- OWASP Dependency-Check
- SonarQube
- Docker
- Docker Compose

## Requisitos

- Docker Desktop instalado.
- Integración de Docker Desktop con WSL habilitada.
- WSL Ubuntu.
- Java 17, en caso de ejecutar el proyecto fuera de Docker.
- Maven Wrapper incluido en el proyecto.
- Backend ejecutándose en `http://localhost:8089`.
- Navegador web.
- Archivo `.env` configurado a partir de `.env.example`.

## Estructura principal

```text
src/main/java/com/duoc/frontend
├── config
├── controller
├── dto
│   ├── request
│   └── response
├── security
├── service
└── view
```

Las vistas Thymeleaf se encuentran en:

```text
src/main/resources/templates
```

Los recursos estáticos se encuentran en:

```text
src/main/resources/static
```

## Configuración de variables de entorno

El frontend utiliza variables de entorno para configurar el puerto de ejecución, la URL del backend, la cookie JWT y el secreto compartido.

Variables principales utilizadas por el frontend:

```bash
SERVER_PORT=8082
BACKEND_URL=http://backend-app:8080
JWT_SECRET=CAMBIAR_POR_UNA_CLAVE_SEGURA_DE_AL_MENOS_32_CARACTERES
JWT_COOKIE_NAME=FRONTEND_AUTH_TOKEN
JWT_COOKIE_SECURE=false
JWT_COOKIE_MAX_AGE_SECONDS=3600
JWT_COOKIE_SAME_SITE=Lax
```

El valor de `JWT_SECRET` debe coincidir con el utilizado por el backend.

El archivo `.env` real no debe ser versionado. Para referencia se puede utilizar `.env.example`.

## Ejecución del frontend con Docker Compose

La forma recomendada de levantar el frontend es mediante Docker Compose.

Antes de levantar el frontend, se recomienda tener el backend ejecutándose, ya que el frontend consume sus endpoints mediante la variable `BACKEND_URL`.

Desde WSL, ingresar a la carpeta del proyecto frontend:

```bash
cd ~/proyecto/SEGURIDAD\ Y\ CALIDAD\ EN\ EL\ DESARROLLO/EFT/EFT_Francisco_Henriquez_frontend
```

Crear archivo `.env` desde el archivo de ejemplo, si corresponde:

```bash
cp .env.example .env
```

Editar las variables de entorno:

```bash
nano .env
```

Construir y levantar el contenedor del frontend:

```bash
docker compose up -d --build
```

Verificar que el contenedor esté activo:

```bash
docker ps
```

Se espera visualizar un contenedor asociado al frontend, por ejemplo:

```text
frontend-app
```

## Validar funcionamiento del frontend

Validar respuesta de la página principal:

```bash
curl -i http://localhost:8082
```

Validar catálogo público:

```bash
curl -i http://localhost:8082/adoption/catalog
```

Abrir frontend en navegador desde WSL:

```bash
explorer.exe http://localhost:8082
```

Abrir catálogo público:

```bash
explorer.exe http://localhost:8082/adoption/catalog
```

Abrir login:

```bash
explorer.exe http://localhost:8082/login
```

## Ejecución local con Maven

También es posible ejecutar el frontend directamente con Maven Wrapper:

```bash
./mvnw clean spring-boot:run
```

Por defecto, el frontend queda disponible en:

```text
http://localhost:8082
```

## Rutas principales

### Página principal

```text
http://localhost:8082
```

### Catálogo público

```text
http://localhost:8082/adoption/catalog
```

### Login

```text
http://localhost:8082/login
```

## Comunicación con backend

El frontend consume el backend mediante la URL configurada en:

```text
BACKEND_URL
```

En ejecución con Docker Compose, se utiliza:

```text
http://backend-app:8080
```

En ejecución local directa, se puede utilizar:

```text
http://localhost:8089
```

Endpoint público consumido por el catálogo:

```text
http://localhost:8089/adoption/pets
```

Validar backend desde WSL:

```bash
curl -i http://localhost:8089/adoption/pets
```

## Seguridad web

El frontend utiliza Spring Security para proteger las vistas privadas y permitir acceso público a las rutas principales.

Características principales:

- Login web mediante formulario.
- Protección CSRF en formularios.
- Token CSRF oculto en el formulario de login.
- Cookie `XSRF-TOKEN` con `SameSite=Lax`.
- Validación de sesión mediante JWT almacenado en cookie.
- Cabecera `Content-Security-Policy`.
- Restricción de carga de recursos externos.
- Rutas públicas y privadas configuradas en Spring Security.

Validar cabecera Content Security Policy:

```bash
curl -I http://localhost:8082/adoption/catalog | grep -i "content-security-policy"
```

## Detener el contenedor

Para detener el frontend levantado con Docker Compose:

```bash
docker compose down
```

## Reconstruir el frontend después de cambios

Cuando se realicen cambios en el código fuente del frontend, se recomienda reconstruir la imagen:

```bash
docker compose down
docker compose up -d --build
```

Luego se puede validar nuevamente el servicio:

```bash
curl -i http://localhost:8082/adoption/catalog
```

## Pruebas unitarias

Ejecutar pruebas unitarias:

```bash
./mvnw clean test
```

El proyecto incluye pruebas JUnit para controladores, servicios, configuración de seguridad y flujos principales del frontend.

## Cobertura con JaCoCo

El proyecto incluye el plugin JaCoCo para generar reportes de cobertura.

Ejecutar pruebas y generar reporte:

```bash
./mvnw clean test
```

Ruta del reporte generado:

```text
target/site/jacoco/index.html
```

Abrir reporte desde WSL:

```bash
explorer.exe "$(wslpath -w target/site/jacoco/index.html)"
```

Cobertura obtenida en la evaluación:

```text
86% de cobertura total de instrucciones
```

## Análisis SCA con OWASP Dependency-Check

El proyecto incluye configuración para OWASP Dependency-Check.

Ejecutar análisis mediante Maven:

```bash
./mvnw dependency-check:check
```

También se puede ejecutar con la versión local standalone:

```bash
~/tools/dependency-check/bin/dependency-check.sh \
  --project "Frontend_EFT" \
  --scan target \
  --format HTML \
  --out reportes/
```

Ruta del reporte:

```text
reportes/dependency-check-report.html
```

Abrir reporte desde WSL:

```bash
explorer.exe "$(wslpath -w reportes/dependency-check-report.html)"
```

## Validación de dependencias actualizadas

Verificar versiones relevantes:

```bash
./mvnw dependency:tree | grep -E "thymeleaf|spring-security-core|spring-core|log4j-api"
```

Versiones validadas:

```text
log4j-api 2.25.4
spring-security-core 7.0.5
spring-core 7.0.7
thymeleaf 3.1.5.RELEASE
thymeleaf-extras-springsecurity6 3.1.4.RELEASE
```

## Análisis estático con SonarQube

Antes de ejecutar el análisis, se debe cargar el token de SonarQube:

```bash
export SONAR_TOKEN='TOKEN_DE_SONARQUBE'
```

Validar que la variable fue cargada:

```bash
echo ${#SONAR_TOKEN}
```

Ejecutar análisis:

```bash
./mvnw clean verify sonar:sonar \
  -Dsonar.projectKey=EFT_Francisco_Henriquez_frontend \
  -Dsonar.projectName=EFT_Francisco_Henriquez_frontend \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token="$SONAR_TOKEN"
```

Abrir SonarQube:

```bash
explorer.exe http://localhost:9000
```

## Análisis OWASP ZAP

OWASP ZAP se utilizó para realizar análisis dinámico sobre rutas del frontend.

Rutas utilizadas:

```text
http://localhost:8082
http://localhost:8082/adoption/catalog
http://localhost:8082/login
```

Los hallazgos detectados inicialmente fueron revisados y corregidos en la configuración de seguridad del frontend.

## Comandos útiles

Ver contenedores activos:

```bash
docker ps
```

Ver logs del frontend:

```bash
docker logs -f frontend-app
```

Compilar sin ejecutar pruebas:

```bash
./mvnw clean package -DskipTests
```

Ejecutar pruebas:

```bash
./mvnw clean test
```

Abrir frontend:

```bash
explorer.exe http://localhost:8082
```

Abrir catálogo público:

```bash
explorer.exe http://localhost:8082/adoption/catalog
```

Abrir login:

```bash
explorer.exe http://localhost:8082/login
```