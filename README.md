# Challenge: Centro de control de misiones

Nombres: Sebastian Cardona Murillo - 2459714
 Walter Lozano - 2459487
 Juan Fernando Jimenez - 2459394

Proyecto base en Java 21 para el challenge de Desarrollo de Software II. Lean [CHALLENGE.md](CHALLENGE.md) antes de comenzar.

El proyecto contiene `Mision`, una consola `CentroControl`, `EvaluadorMision`, un cliente HTTP `GaleriaNasa` y las pruebas del proyecto. La regla de capacidad ya está implementada. No hay Dockerfile ni workflow; son parte del reto. Observabilidad es opcional.

## Planeación de la misión

### Datos acordados

- **Nombre de la mision:** Aurora.
- **Nave:** Ares I.
- **Capacidad maxima:** 1.000 kg.
- **Cargas de ejemplo:**
  - Mision aprobada: 400 kg y 600 kg, con un peso total de 1.000 kg.
  - Mision rechazada: 400 kg y 601 kg, con un peso total de 1.001 kg.
  - Carga negativa: -1 kg, que debe considerarse datos invalidos.
  - Lista vacia: peso total de 0 kg, que se acepta si la capacidad es positiva.

### Decisiones del equipo

- La capacidad debe ser mayor que cero.
- Ningun peso de carga puede ser negativo.
- Una mision se acepta cuando el peso total es menor o igual a la capacidad.
- Una mision se rechaza cuando el peso total supera la capacidad.
- La lista vacia se acepta con peso total cero.
- Se usa una suma de tipo long para evitar el desbordamiento de int con sumas grandes.
- La entrada se valida antes de calcular y mostrar el resultado.

### Recorrido de la solicitud

Argumentos de consola
  → CentroControl
  → Conversión de capacidad y pesos
  → Creación de Mision
  → EvaluadorMision.puedeDespegar
  → Validación de capacidad y pesos
  → Suma segura del peso total
  → Decisión aceptada o rechazada
  → Mensaje en consola

Las pruebas siguen una ruta paralela:

Prueba JUnit
  → Creacion de Mision con entrada conocida
  → EvaluadorMision.puedeDespegar
  → Resultado esperado
  → Comparación con el resultado observado
  → Reporte build/reports/tests/test/index.html

La mision Aurora se utiliza como caso demostrativo, pero la regla implementada funciona con cualquier nombre de mision, nave y capacidad entregada a `Mision`.

## Preparación

Se necesita Java 21 y, para la primera descarga de Gradle y dependencias, acceso a internet. Desde la raíz:

```bash
chmod +x gradlew
./gradlew clean test
./gradlew classes
java -cp build/classes/java/main CentroControl --galeria
java -cp build/classes/java/main CentroControl Aurora 1000 400 600
```

En Windows usen `gradlew.bat` en lugar de `./gradlew` y no necesitan `chmod`. La galería consulta la API pública de imágenes NASA y devuelve JSON; necesita conexión. La ejecución de Aurora muestra si la carga cabe en la nave según la regla implementada. La galería es informativa y no determina si la misión puede despegar.

## Ejecutar con Docker

Una imagen es una plantilla empaquetada con el entorno y las clases compiladas. Un contenedor es una instancia creada desde esa imagen.

La construccion usa dos etapas: la primera compila y prueba con JDK 21, y la segunda ejecuta `CentroControl` con JRE 21.

Desde la raiz:

```bash
docker build -t centro-walterneitor:1.0 .
docker run --rm centro-walterneitor:1.0 Aurora 1000 400 600
docker run --rm centro-walterneitor:1.0 Aurora 1000 400 601
```

Resultados observados:

- Con cargas de 400 kg y 600 kg, el resultado fue `APROBADA`.
- Con cargas de 400 kg y 601 kg, el resultado fue `RECHAZADA: capacidad superada`.
- `--rm` elimina los contenedores terminados, pero conserva la imagen.
- Si cambia el codigo, debe volver a ejecutarse `docker build` para crear una imagen que incluya el cambio.

### Compartir como archivo, opcion A

En el computador que construyo la imagen:

```bash
docker save -o centro-walterneitor.tar centro-walterneitor:1.0
```

El archivo generado se llama `centro-walterneitor.tar`. Se selecciona ese nombre en el comando `-o`, por lo que puede cambiarse si el equipo prefiere otro.

En el computador que recibe el archivo:

```bash
docker load -i centro-walterneitor.tar
docker run --rm centro-walterneitor:1.0 Aurora 1000 400 600
```

`docker save` exporta la imagen y su etiqueta. `docker load` importa la imagen al Docker del otro computador. Esta opcion no reemplaza el Dockerfile ni publica automaticamente la imagen en internet.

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
