# Challenge: Centro de control de misiones

Proyecto base en Java 21 para el challenge de Desarrollo de Software II. Lean [CHALLENGE.md](CHALLENGE.md) antes de comenzar.

El proyecto contiene `Mision`, una consola `CentroControl`, `EvaluadorMision`, un cliente HTTP `GaleriaNasa` y pruebas JUnit 5. La regla de capacidad está implementada y probada. GitHub Actions ejecuta las pruebas en Java 21. Observabilidad es opcional.

## Preparación

Se necesita Java 21 y, para la primera descarga de Gradle y dependencias, acceso a internet. Desde la raíz:

```bash
chmod +x gradlew
./gradlew clean test
./gradlew classes
java -cp build/classes/java/main CentroControl --galeria
java -cp build/classes/java/main CentroControl Aurora 1000 400 600
```

En Windows usen `gradlew.bat` en lugar de `./gradlew` y no necesitan `chmod`. La galería consulta la API pública de imágenes NASA y devuelve JSON; necesita conexión. La misión Aurora con capacidad de 1000 kg y cargas de 400 kg y 600 kg debe ser aprobada. La galería es informativa y no determina si la misión puede despegar. Las pruebas incluyen las reglas de capacidad.

## ¿Qué aporta la API de la NASA y cómo la consultamos?

Una API es una forma de solicitar datos a otro servicio. En este proyecto, `GaleriaNasa` consulta la **NASA Image and Video Library** para obtener información sobre imágenes relacionadas con Apollo. La API no evalúa si la carga cabe en la nave: es una consulta informativa, separada de la regla de negocio.

La dirección utilizada es:

```text
https://images-api.nasa.gov/search?q=apollo&media_type=image&page_size=3
```

- `search` identifica la búsqueda.
- `q=apollo` indica el texto que queremos buscar.
- `media_type=image` solicita resultados de imágenes.
- `page_size=3` pide hasta tres resultados por página.

El método HTTP es **GET** porque estamos solicitando información. La API responde con JSON, un texto que representa los datos con objetos y listas. Su estructura puede contener, por ejemplo:

```json
{
  "collection": {
    "items": [
      {
        "data": [
          {
            "nasa_id": "identificador-del-recurso",
            "title": "Título del recurso",
            "description": "Descripción del recurso"
          }
        ],
        "links": [
          { "href": "https://...", "rel": "preview" }
        ]
      }
    ]
  }
}
```

Este fragmento es **ilustrativo**: los valores reales cambian y no todos los resultados incluyen los mismos campos. `collection.items` agrupa los resultados; `data` puede incluir el identificador, el título y la descripción; `links` puede incluir una dirección de vista previa. Una URL de imagen es un enlace al recurso: el contenido de la imagen se obtiene aparte.

### ¿Qué hace el proyecto con la respuesta?

1. `CentroControl` reconoce el argumento `--galeria` y llama a `GaleriaNasa`.
2. `GaleriaNasa` construye la solicitud GET con `HttpClient` y establece tiempos de espera.
3. Si recibe HTTP **200**, devuelve el cuerpo de la respuesta como un `String`.
4. `CentroControl` muestra ese JSON completo en la consola. **La base todavía no extrae por separado el título, el identificador ni las imágenes.**
5. Si ocurre un problema de conexión o la respuesta HTTP no es 200, el programa informa que no pudo consultar la galería.

Para comprobar la consulta real, desde la raíz y después de compilar:

```bash
./gradlew classes
java -cp build/classes/java/main CentroControl --galeria
```

En Windows reemplacen `./gradlew` por `gradlew.bat`. Comparen la salida con la dirección abierta en el navegador. La respuesta y las imágenes pueden cambiar; no se espera un título fijo. Necesitan internet y que la API esté disponible. Si no responde, registren el error observado y no lo presenten como un resultado exitoso.

### ¿Qué comprueba la prueba automatizada?

`GaleriaNasaTest` inicia un **servidor local simulado** que devuelve un JSON conocido y comprueba que el cliente recibe ese cuerpo. La prueba no necesita consultar la NASA y no demuestra que el servicio real esté disponible. La consulta de consola anterior permite comprobar la integración real por separado.

Documentación: [NASA Image and Video Library API](https://images.nasa.gov/docs/images.nasa.gov_api_docs.pdf) y [Java HttpClient](https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.html).

## Docker: construir y ejecutar

Se necesita Docker instalado y en ejecución. Desde la raíz del repositorio, construyan la imagen `control-misiones`:

```bash
docker build -t control-misiones .
```

El `Dockerfile` tiene dos etapas: usa JDK 21 para compilar y ejecutar `./gradlew clean test`, luego copia las clases compiladas a una imagen JRE 21. Normaliza los finales de línea de `gradlew` para que también funcione al construir desde un checkout de Windows. La construcción ejecuta las pruebas; si fallan, la imagen no se crea. El `ENTRYPOINT` permite pasar al programa el nombre de la misión, la capacidad y sus cargas.

Prueben una misión aceptada y otra rechazada:

```bash
docker run --rm control-misiones Aurora 1000 400 600
docker run --rm control-misiones Aurora 1000 400 601
```

Resultados observados al ejecutar esos comandos:

```text
# Aurora 1000 400 600
Misión: Aurora
APROBADA
```

```text
# Aurora 1000 400 601
Misión: Aurora
RECHAZADA: capacidad superada
```

La imagen ejecuta OpenJDK Temurin 21.0.13.1. Ambos comandos finalizaron con código 0. Son iguales en PowerShell y en la terminal de Windows; ejecútenlos desde la raíz del repositorio. `--rm` elimina el contenedor cuando termina, pero conserva la imagen.

Una **imagen** es el paquete creado a partir del Dockerfile y contiene lo necesario para ejecutar la aplicación. Un **contenedor** es una instancia en ejecución de esa imagen. Si cambian el código, deben reconstruir la imagen con `docker build` para que incluya los cambios.

### Imagen publicada en Docker Hub

La imagen está publicada como repositorio público en [Docker Hub: progjuan317/control-misiones](https://hub.docker.com/r/progjuan317/control-misiones). No necesitan descargar el código fuente ni construir la imagen. Solo necesitan Docker Engine en ejecución e internet para descargarla; no necesitan instalar Java ni Gradle en el computador.

Las etiquetas disponibles son `v1.0.0` y `latest`. Descarguen la versión estable y, si lo desean, también la etiqueta más reciente:

```bash
docker pull progjuan317/control-misiones:v1.0.0
docker pull progjuan317/control-misiones:latest
```

Ejecuten una misión aceptada y otra rechazada:

```bash
docker run --rm progjuan317/control-misiones:v1.0.0 Aurora 1000 400 600
docker run --rm progjuan317/control-misiones:latest Aurora 1000 400 601
```

Resultados observados al ejecutar las etiquetas publicadas después de verificar `docker pull`:

```text
# progjuan317/control-misiones:v1.0.0 Aurora 1000 400 600
Misión: Aurora
APROBADA
```

```text
# progjuan317/control-misiones:latest Aurora 1000 400 601
Misión: Aurora
RECHAZADA: capacidad superada
```

## ¿Quieren ejecutar la imagen de un compañero en otro computador?

La imagen también se puede compartir como archivo, o descargar directamente desde el repositorio público de Docker Hub indicado arriba.

### Opción A: compartir un archivo, sin publicar en un registro

**En el computador de quien construyó la imagen**, desde cualquier carpeta donde quiera guardar el archivo:

```bash
docker image ls
docker save -o control-misiones.tar control-misiones
```

`docker save` guarda la imagen y su etiqueta en el archivo `control-misiones.tar`. Compartan ese archivo con su compañero usando el medio que acuerden. Puede ser grande: verifiquen su tamaño antes de enviarlo.

**En el computador que recibe el archivo**, ubiquen la terminal en la carpeta donde lo guardaron y ejecuten:

```bash
docker load -i control-misiones.tar
docker image ls
docker run --rm control-misiones Aurora 1000 400 600
```

`docker load` incorpora la imagen al Docker de ese computador; `docker image ls` permite confirmar el nombre y la etiqueta. `docker run` crea y ejecuta un contenedor a partir de esa imagen. El ejemplo debe mostrar que la misión fue aprobada. `--rm` elimina el contenedor al terminar, pero conserva la imagen.

### Opción B: compartir mediante Docker Hub

La imagen pública está disponible en [Docker Hub: progjuan317/control-misiones](https://hub.docker.com/r/progjuan317/control-misiones), con las etiquetas `v1.0.0` y `latest`. Para descargarla y ejecutarla, sigan los comandos de la sección anterior; no se necesita iniciar sesión en Docker Hub. La persona receptora puede usar cualquiera de las dos etiquetas.

La imagen conserva lo que se incluyó al construirla, pero no garantiza por sí sola que todos los servicios externos estén disponibles. Por ejemplo, consultar la galería de NASA seguirá requiriendo conexión y que la API responda. Anoten el comando y los argumentos usados para que otra persona pueda repetir la comprobación.
