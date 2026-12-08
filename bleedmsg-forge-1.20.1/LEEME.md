# Bleed Message (Minecraft 1.20.1 · Forge)

Cuando un jugador cae por **PlayerRevive**, ve en rojo **"¡NOMBRE se está desangrando!"**
en la fuente rúnica, con las letras parpadeando y estabilizándose, igual que en el video.

- Solo hace falta en el **servidor** (los clientes no instalan nada).
- Detecta la caída leyendo el dato `playerrevive:bleeding` del jugador.
- Necesita Forge 47.x (1.20.1) y PlayerRevive instalado.

## Cómo obtener el .jar

### Opción A – GitHub (sin instalar nada)
1. Crea un repositorio nuevo en github.com (puede ser privado).
2. Sube **todo el contenido de esta carpeta**, incluida la carpeta oculta `.github`
   (en la web: *Add file → Upload files*; arrastra las carpetas desde tu PC).
3. Entra en la pestaña **Actions**. Verás "Compilar mod" corriendo (tarda unos minutos).
4. Cuando termine, abre esa ejecución y descarga **bleedmsg-jar** (abajo, en *Artifacts*).
   Dentro está `bleedmsg-1.20.1-1.0.0.jar`.

### Opción B – En tu PC
Necesitas Java 17 y Gradle 8.1.x:

    gradle build

El jar queda en `build/libs/`.

## Instalar
1. Copia el `.jar` en la carpeta `mods` del servidor (junto a PlayerRevive).
2. Arranca el servidor.

## Probar
- `/bleedmsg test`  → muestra el efecto 5 s sobre ti, sin caer.
- `/bleedmsg debug` → estando en el suelo, dice si el mod te detecta como "sangrando"
  y muestra tus datos (`ForgeData`).
  Si la clave se llama distinto, cámbiala en `config/bleedmsg-common.toml` (`bleedingKey`).

## Ajustes (`config/bleedmsg-common.toml`, se crea al arrancar)
Color, texto, fuente, duración del parpadeo y del mensaje, y `nearbyRadius`
(si es > 0, los jugadores cercanos ven un aviso en la barra de acciones).
