# Challenge: Centro de control de misiones

Proyecto base en Java 21 para el challenge de Desarrollo de Software II. Lean [CHALLENGE.md](CHALLENGE.md) antes de comenzar.

El proyecto contiene `Mision`, una consola `CentroControl`, `EvaluadorMision`, un cliente HTTP `GaleriaNasa` y dos pruebas iniciales. La regla de capacidad **está pendiente**: al intentar evaluar una misión, el programa informa que deben implementarla. No hay Dockerfile ni workflow; son parte del reto. Observabilidad es opcional.

## Preparación

Se necesita Java 21 y, para la primera descarga de Gradle y dependencias, acceso a internet. Desde la raíz:

```bash
chmod +x gradlew
./gradlew clean test
./gradlew classes
java -cp build/classes/java/main CentroControl --galeria
java -cp build/classes/java/main CentroControl Aurora 1000 400 600
```

En Windows usen `gradlew.bat` en lugar de `./gradlew` y no necesitan `chmod`. La galería consulta la API pública de imágenes NASA y devuelve JSON; necesita conexión. La ejecución de Aurora inicialmente indica que la regla está pendiente. La galería es informativa y no determina si la misión puede despegar. Las pruebas existentes no prueban todavía la regla de capacidad.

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

## ¿Quieren ejecutar la imagen de un compañero en otro computador?

**Exploración opcional:** una imagen Docker es un paquete construido con la aplicación y lo necesario para ejecutarla; un contenedor es una instancia que se crea y ejecuta a partir de esa imagen. Para este challenge, primero deben implementar la regla, crear el Dockerfile y construir la imagen. Estas instrucciones suponen que ambos computadores tienen Docker instalado y en ejecución, y que la imagen se construyó como `centro-misiones:1.0`. Compartir la imagen no es un requisito obligatorio del reto.

### Opción A: compartir un archivo, sin publicar en un registro

**En el computador de quien construyó la imagen**, desde cualquier carpeta donde quiera guardar el archivo:

```bash
docker image ls
docker save -o centro-misiones.tar centro-misiones:1.0
```

`docker save` guarda la imagen y su etiqueta en el archivo `centro-misiones.tar`. Compartan ese archivo con su compañero usando el medio que acuerden. Puede ser grande: verifiquen su tamaño antes de enviarlo.

**En el computador que recibe el archivo**, ubiquen la terminal en la carpeta donde lo guardaron y ejecuten:

```bash
docker load -i centro-misiones.tar
docker image ls
docker run --rm centro-misiones:1.0 Aurora 1000 400 600
```

`docker load` incorpora la imagen al Docker de ese computador; `docker image ls` permite confirmar el nombre y la etiqueta. `docker run` crea y ejecuta un contenedor a partir de esa imagen. Si implementaron la regla y el `ENTRYPOINT` como se pide, el ejemplo debe mostrar que la misión fue aprobada. `--rm` elimina el contenedor al terminar, pero conserva la imagen.

### Opción B: compartir mediante Docker Hub

Un registro como Docker Hub permite publicar una imagen para que otra persona la descargue. El nombre indica dónde buscarla. En estos ejemplos, **reemplacen `tuusuario` por la cuenta real** y creen o seleccionen un repositorio de imágenes al que puedan publicar. Confirmen que la persona receptora tenga permiso si el repositorio es privado.

**Quien publica**, después de construir `centro-misiones:1.0`:

```bash
docker login
docker tag centro-misiones:1.0 tuusuario/centro-misiones:1.0
docker push tuusuario/centro-misiones:1.0
```

`docker tag` añade un nombre que incluye la cuenta, el repositorio y la etiqueta `1.0`; `docker push` publica esa imagen en el registro. `docker login` solicita autenticación de forma interactiva: no escriban contraseñas ni tokens en el código o en el repositorio. Informen al compañero el **nombre y etiqueta exactos** que publicaron.

**Quien recibe** sustituye el nombre por el que le compartieron y ejecuta:

```bash
docker pull tuusuario/centro-misiones:1.0
docker image ls
docker run --rm tuusuario/centro-misiones:1.0 Aurora 1000 400 600
```

`docker pull` descarga la imagen identificada por ese nombre y etiqueta. Si es privada, el receptor necesitará permisos e iniciar sesión. Como alternativa, pueden compartir el código y el Dockerfile para que su compañero construya su propia imagen con `docker build`; en ese caso comparte el proyecto y la receta de construcción.

La imagen conserva lo que se incluyó al construirla, pero no garantiza por sí sola que todos los servicios externos estén disponibles. Por ejemplo, consultar la galería de NASA seguirá requiriendo conexión y que la API responda. Anoten el comando y los argumentos usados para que otra persona pueda repetir la comprobación.

## Entrega del equipo 3

La misión se aprueba si el peso total cabe en la nave. La capacidad debe ser mayor que cero y los pesos deben ser mayores o iguales a cero.

### Requisitos y ejecución

Usar Git, JDK 21 para la ejecución local y Docker en funcionamiento para la prueba en contenedores. Se necesita internet para la primera descarga de dependencias e imágenes y para la consulta real a NASA.

Desde la raíz del proyecto, ejecutar `./gradlew clean test classes` en Linux o macOS, o `.\gradlew.bat clean test classes` en PowerShell. Luego ejecutar los casos de consola.

```text
java -cp build/classes/java/main CentroControl Aurora 1000 400 600
java -cp build/classes/java/main CentroControl Aurora 1000 400 601
java -cp build/classes/java/main CentroControl Aurora 1000 -1
java -cp build/classes/java/main CentroControl --galeria
```

```bash
docker build -t centro-misiones:1.0 .
docker run --rm centro-misiones:1.0 Aurora 1000 400 600
docker run --rm centro-misiones:1.0 Aurora 1000 400 601
```

El `Dockerfile` usa JDK 21 para compilar y probar, y JRE 21 para ejecutar las clases compiladas. Un contenedor es una instancia de la imagen. Si cambia el código, hay que reconstruir la imagen para incluir las clases nuevas.

### Ficha de comprobación

Gradle ejecutó **10 pruebas con 0 fallos**. El reporte local está en `build/reports/tests/test/index.html`.

| Caso | Entrada | Esperado | Riesgo cubierto | Observado y evidencia |
| --- | --- | --- | --- | --- |
| Capacidad exacta | 1000 kg con 400 y 600 kg | Aprobar | Excluir el límite | Prueba aprobada y salida `APROBADA` en consola |
| Carga superior | 1000 kg con 400 y 601 kg | Rechazar | Aceptar un exceso de 1 kg | Prueba aprobada y salida `RECHAZADA` en consola |
| Carga inferior | 1000 kg con 400 y 599 kg | Aprobar | Rechazar una carga que cabe | Prueba aprobada |
| Peso negativo | 1000 kg con 1001 y -1 kg | Lanzar `IllegalArgumentException` | Compensar un exceso con un peso negativo | Prueba aprobada. Con una única carga de -1 kg, la consola mostró datos inválidos |
| Capacidad inválida | 0 kg y -1 kg, ambos sin carga | Lanzar `IllegalArgumentException` | Aceptar capacidades inválidas | Pasaron los dos casos de la prueba |
| Carga vacía | 1000 kg sin carga | Aprobar con peso total cero | Rechazar una lista vacía | Prueba aprobada |
| Pesos grandes | Capacidad y dos cargas de `Integer.MAX_VALUE` kg | Rechazar | Desbordar la suma | Prueba aprobada |
| Galería simulada | Servidor local con un JSON conocido | Recibir el mismo cuerpo | Depender de un servicio externo para probar el cliente | Pasó `GaleriaNasaTest` |
| Consulta real a NASA | `CentroControl --galeria` | Recibir resultados de Apollo en JSON | Fallo de conexión o respuesta HTTP incorrecta | Llegaron tres resultados, incluido `PIA24439` (`Apollo Footprint`) |
| Docker | Construcción de la imagen y los dos ejemplos de Aurora | Pasar las pruebas y mostrar una aprobación y un rechazo | Perder clases o argumentos entre etapas | La construcción pasó. Se observaron `APROBADA` y `RECHAZADA: capacidad superada` |
| GitHub Actions | Push o Pull Request | Ejecutar las pruebas con Java 21 y subir el reporte si se genera | Perder el reporte si falla una prueba | Pasaron las 10 pruebas. El artefacto `reporte-pruebas` se descargó desde la [ejecución de Actions](https://github.com/lclucumi/desarrollo-software-ii-reto-github-actions/actions/runs/46172738519) |
