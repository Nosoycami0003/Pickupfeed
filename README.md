# Pickup Feed (Fabric, 26.3 / 26.4)

Mod **solo de cliente**: muestra en una esquina lo que recoges (`+3 Diamante`), con texto de tamano ajustable.
No usa paquetes ni mixins, solo lee tu propio inventario 5 veces por segundo. Funciona en cualquier servidor.

## Instalar
Pon el .jar en `mods/` junto con Fabric API (misma version de Minecraft). Necesita Java 25.

## Ajustar el tamano
Edita `config/pickupfeed.properties` mientras juegas; se recarga solo en unos 3 segundos.

| clave | que hace |
|---|---|
| `scale` | tamano del texto, 0.3 a 4 (1.0 = normal) |
| `corner` | `bottom_right`, `bottom_left`, `top_right`, `top_left` |
| `max_lines` | lineas visibles a la vez |
| `seconds` | duracion de cada aviso |
| `margin` | separacion del borde |

## Compilar

### Opcion A: sin instalar nada (GitHub Actions)
1. Sube esta carpeta a un repositorio nuevo en GitHub.
2. Pestana **Actions** → ejecuta el workflow `build`.
3. Descarga el artifact `pickupfeed-jar`.

### Opcion B: en tu PC
Necesitas JDK 25 y Gradle 9.8.0 (o abrir la carpeta en IntelliJ):

```
gradle build
```
El jar queda en `build/libs/` (el que NO termina en `-sources`).

## Cambiar de 26.3 a 26.4
En `gradle.properties` comenta el bloque de 26.3 y descomenta el de 26.4.
