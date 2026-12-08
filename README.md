# Chess-software

## Objetivo
Como principales objetivos de este proyecto encontramos el diseño, implementación y documentación de un motor de ajedrez multijugador en tiempo 
real aplicando los principios de la arquitectura hexagonal y garantizando el desacoplamiento entre backend y frontend. 
Por una parte tenemos el modelado del dominio como serían la sala, partida, tablero, reglas... manteniendo el núcleo libre de dependencias. 
También tenemos la construcción de un backend autónomo que mediante HTTP y WebSockets permite crear salas, emparejar por código... 
Y por último el desarrollo del frontend con separación de responsabilidades separando la vista del tablero de los casos de uso y del adaptador de red 
mediante un puerto de servicio, además con este proyecto se asegura la persistencia y gestión de errores.

## Cómo compilar y ejecutar
El proyecto requiere **JDK 21** y **Apache Maven 3.9+** (o el Maven integrado de IntelliJ IDEA). Para compilar todo el proyecto desde la raíz ejecuta `mvn clean compile`.

1. **Arrancar el backend (`game-service`):**
   Ejecuta `game-service/src/main/java/software/ulpgc/chess/infrastructure/Main.java`. Por defecto escucha en **`0.0.0.0:8080`** (configurable con las variables de entorno `HOST` y `PORT`) y guarda las salas y partidas en ficheros JSON dentro de las carpetas locales `rooms/` y `games/`. Si se definen las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`, utiliza persistencia en **MySQL**.
2. **Arrancar el frontend (`chess-client`):**
   Con el servidor encendido, ejecuta `chess-client/src/main/java/software/ulpgc/chess/client/infrastructure/ClientMain.java`.
   - **Modo solitario contra IA:** Abre una ventana del cliente, elige dificultad y pulsa **Jugar vs IA**.
   - **Modo multijugador:** Abre dos ventanas del cliente; cada usuario elige un nombre, uno pulsa **Crear Sala** y el otro se une introduciendo el código de 6 caracteres o seleccionándola en **Listar Abiertas**.
   - **Modo aislado sin servidor:** Ejecuta `ClientMain` con el argumento `--fake` (o `CHESS_OFFLINE=true`) para usar `FakeChessServiceAdapter` en memoria.

## Dependencias y versión de JDK.
JDK 21
* **`game-service` (Backend):**
  * `io.javalin:javalin:6.5.0` — Servidor HTTP REST y WebSockets. 
  * `com.google.code.gson:gson:2.12.1` — Serialización y deserialización JSON. 
  * `com.mysql:mysql-connector-j:9.2.0` — Conector JDBC para persistencia opcional en MySQL. 
  * `org.slf4j:slf4j-simple:2.0.17` — Registro de logs del servidor. 
  * `org.junit.jupiter:junit-jupiter:5.12.0` *(test)* — Framework de pruebas unitarias. 

* **`chess-client` (Frontend):**
  * `software.ulpgc.chess:game-service:1.0-SNAPSHOT` — Reutilización del modelo de dominio y reglas de validación. 
  * `com.google.code.gson:gson:2.12.1` — Construcción de peticiones JSON hacia la API. 
  * `org.junit.jupiter:junit-jupiter:5.12.0` *(test)* — Framework de pruebas unitarias.

## Estructura de clases

chess-software/ 
├── pom.xml 
├── .gitignore 
├── README.md 
├── docs/ 
│   ├── 01-lobby-sala.png 
│   ├── 02-partida-en-curso.png 
│   └── 03-historico-replay.png 
├── game-service/ 
│   ├── pom.xml 
│   └── src/main/java/software/ulpgc/chess/ 
│       ├── architecture/ 
│       │   ├── Operation.java 
│       │   ├── model/ 
│       │   │   ├── Board.java 
│       │   │   ├── ChatMessage.java 
│       │   │   ├── Game.java 
│       │   │   ├── Move.java 
│       │   │   ├── Position.java 
│       │   │   ├── Room.java 
│       │   │   ├── State.java 
│       │   │   ├── TimeControl.java 
│       │   │   └── board/ 
│       │   │       ├── Color.java 
│       │   │       ├── File.java 
│       │   │       ├── Piece.java 
│       │   │       ├── Rank.java 
│       │   │       └── Square.java 
│       │   ├── domain/ 
│       │   │   ├── AlgebraicNotation.java 
│       │   │   ├── DrawDetector.java 
│       │   │   └── MoveValidator.java 
│       │   ├── ports/ 
│       │   │   ├── in/ 
│       │   │   │   ├── CheckTimeoutUseCase.java 
│       │   │   │   ├── CreateRoomUseCase.java 
│       │   │   │   ├── GetGameUseCase.java 
│       │   │   │   ├── GetHistoryUseCase.java 
│       │   │   │   ├── GetRoomUseCase.java 
│       │   │   │   ├── JoinRoomUseCase.java 
│       │   │   │   ├── ListRoomsUseCase.java 
│       │   │   │   ├── OfferDrawUseCase.java 
│       │   │   │   ├── PlayMoveUseCase.java 
│       │   │   │   ├── RequestRematchUseCase.java 
│       │   │   │   ├── ResignGameUseCase.java 
│       │   │   │   └── SendChatMessageUseCase.java 
│       │   │   └── out/ 
│       │   │       ├── GameDeserializer.java 
│       │   │       ├── GameSerializer.java 
│       │   │       ├── GameStore.java 
│       │   │       ├── Input.java 
│       │   │       ├── Output.java 
│       │   │       ├── RoomDeserializer.java 
│       │   │       ├── RoomNotifier.java 
│       │   │       ├── RoomSerializer.java 
│       │   │       └── RoomStore.java 
│       │   ├── usecases/ 
│       │   │   ├── CheckTimeout.java 
│       │   │   ├── CreateRoom.java 
│       │   │   ├── GetGame.java 
│       │   │   ├── GetHistory.java 
│       │   │   ├── GetRoom.java 
│       │   │   ├── JoinRoom.java 
│       │   │   ├── ListRooms.java 
│       │   │   ├── OfferDraw.java 
│       │   │   ├── PlayMove.java 
│       │   │   ├── RequestRematch.java 
│       │   │   ├── ResignGame.java 
│       │   │   └── SendChatMessage.java 
│       │   └── operations/ 
│       │       ├── CreateRoomOperation.java 
│       │       ├── GetRoomOperation.java 
│       │       ├── JoinRoomOperation.java 
│       │       ├── ListRoomsOperation.java 
│       │       ├── OfferDrawOperation.java 
│       │       ├── RematchOperation.java 
│       │       ├── ResignOperation.java 
│       │       ├── RetrieveGameOperation.java 
│       │       ├── SendChatOperation.java 
│       │       ├── TimeoutOperation.java 
│       │       └── UpdateGameOperation.java 
│       └── infrastructure/ 
│           ├── Main.java 
│           └── adapters/ 
│               ├── JavalinContextInput.java 
│               ├── JavalinContextOutput.java 
│               ├── JsonGameCodec.java 
│               ├── WebSocketRoomNotifier.java 
│               └── persistence/ 
│                   ├── FileGameStore.java 
│                   ├── FileRoomStore.java 
│                   └── MySqlGameStore.java 
└── chess-client/ 
    ├── pom.xml 
    └── src/main/java/software/ulpgc/chess/client/ 
        ├── architecture/ 
        │   ├── ai/ 
        │   │   ├── AiDifficulty.java 
        │   │   └── ChessAiEngine.java 
        │   ├── ports/ 
        │   │   └── ChessServicePort.java 
        │   └── usecases/ 
        │       ├── CheckTimeoutUseCase.java 
        │       ├── CreateRoomUseCase.java 
        │       ├── JoinRoomUseCase.java 
        │       ├── ListRoomsUseCase.java 
        │       ├── MakeMoveUseCase.java 
        │       ├── OfferDrawUseCase.java 
        │       ├── RematchUseCase.java 
        │       ├── ResignUseCase.java 
        │       ├── SendChatUseCase.java 
        │       └── SyncGameUseCase.java 
        └── infrastructure/ 
            ├── ClientMain.java 
            └── adapters/ 
                ├── FakeChessServiceAdapter.java 
                ├── HttpChessServiceAdapter.java 
                └── ui/ 
                    ├── ChessBoardPanel.java 
                    ├── ChessSoundPlayer.java 
                    ├── HistoryReplayPanel.java 
                    ├── LobbyFrame.java 
                    └── MaterialSummary.java 

### Clases principales
- **`Main` y `ClientMain`:** Puntos de entrada independientes del servidor y del cliente; ensamblan dependencias y arrancan Javalin y Swing respectivamente.
- **`Room` y `Game`:** Entidades centrales de dominio que almacenan el estado de la sala, tablero, relojes, chat, historial SAN y resultado.
- **`MoveValidator` y `DrawDetector`:** Motor de reglas FIDE encargado de validar movimientos legales y detectar jaque mate o tablas.
- **`JsonGameCodec` y `WebSocketRoomNotifier`:** Adaptadores del servidor para serialización JSON y difusión en tiempo real por sala.
- **`LobbyFrame`, `ChessBoardPanel` y `HttpChessServiceAdapter`:** Interfaz gráfica principal, tablero interactivo y adaptador HTTP/WebSocket del cliente.


## Reglas implementadas y límites conocidos
- **Reglas de ajedrez:** Se implementan las reglas completas de la FIDE: movimiento y captura de todas las piezas, detección de jaque y clavadas, 
  enroque corto y largo, captura al paso (*en passant*), promoción de peón, jaque mate, rey ahogado, insuficiencia de material, triple repetición y regla de los 50 movimientos. 
  Como límite explícito, las tablas por triple repetición o 50 movimientos se aplican automáticamente sin requerir reclamación manual. 
- **Persistencia:** Por defecto las salas y partidas se guardan como ficheros JSON locales (`rooms/` y `games/`) y opcionalmente en MySQL mediante JDBC (`DB_URL`). 
  No hay gestión de cuentas con contraseña ni autenticación persistente; los usuarios se identifican por alias de sesión. 
- **Concurrencia y comunicación:** El estado autoritativo reside en el servidor; si se producen microcortes en el WebSocket (`/ws/rooms/{code}`), `HttpChessServiceAdapter` reconecta automáticamente y 
  mantiene un refresco periódico de respaldo cada 1,5 segundos. En caso de caída total del servidor durante una partida, el cliente notifica el error de red sin bloquear la interfaz.
  
## Arquitectura de Sistemas
El sistema sigue un modelo **cliente-servidor desacoplado** dividido en dos módulos Maven independientes que se comunican en tiempo real:
```text
[ Frontend: chess-client ]  --- HTTP REST (JSON) --->  [ Backend: game-service ]  --->  [ Persistencia ]
     (Interfaz Swing)       <== WebSocket (Push) ===      (Javalin + Reglas)          (JSON / MySQL)
```

* **Frontend (`chess-client`):** Aplicación de escritorio en Java Swing encargada de dibujar el tablero, capturar los movimientos y mostrar relojes, chat e histórico. Nunca accede directamente a los archivos ni a la base de datos.
* **Backend (`game-service`):** Servidor autónomo hecho con **Javalin 6.5.0** y **Gson 2.12.1** que gestiona las salas, valida las reglas FIDE, controla los relojes y sincroniza el estado entre jugadores.
* **Persistencia / Base de Datos:** Por defecto guarda las salas y partidas en ficheros JSON locales (`rooms/` y `games/`). Si se configura la variable `DB_URL`, utiliza una base de datos **MySQL** (`mysql-connector-j:9.2.0`) sin cambiar la lógica del servidor.
* **Contrato de Comunicación:**
  * **HTTP REST (`application/json`):** Para crear/listar/unirse a salas (`POST /rooms`, `GET /rooms`, `GET /rooms/{code}`, `POST /rooms/{code}/join`), ejecutar acciones de partida (`POST /rooms/{code}/moves`, `/draw`, `/resign`, `/rematch`, `/timeout`, `/chat`) y consultar el histórico (`GET /games`, `GET /games/{id}`). Responde con errores semánticos (`400` datos inválidos, `403` turno incorrecto, `404` no encontrado, `422` jugada ilegal).
  * **WebSocket (`ws://host:port/ws/rooms/{code}`):** Canal en tiempo real que avisa al instante a ambos clientes cada vez que hay una jugada, mensaje de chat, oferta de tablas o revancha.

---

## Arquitectura Hexagonal del Backend (`game-service`)

El servidor separa el núcleo de negocio (`architecture`) de las tecnologías externas (`infrastructure`), de modo que las reglas del juego no dependen de Javalin ni de la base de datos:

* **Modelo y Dominio (`software.ulpgc.chess.architecture.model` y `domain`):**
  * Entidades puras e inmutables: `Room`, `Game`, `Position`, `Board`, `Move`, `State`, `TimeControl` y `Square`.
  * Reglas de ajedrez: `MoveValidator`, `DrawDetector` y `AlgebraicNotation`.
* **Puertos (`architecture.ports.in` y `architecture.ports.out`):**
  * *Entrada:* Interfaces de casos de uso como `CreateRoomUseCase`, `JoinRoomUseCase`, `PlayMoveUseCase`, `OfferDrawUseCase`, `ResignGameUseCase` o `GetHistoryUseCase`.
  * *Salida:* Interfaces `GameStore`, `RoomStore`, `RoomNotifier`, `Input` y `Output`.
* **Casos de Uso y Operaciones (`architecture.usecases` y `operations`):**
  * Implementaciones (`CreateRoom`, `JoinRoom`, `PlayMove`, etc.) y clases `*Operation` (`CreateRoomOperation`, `UpdateGameOperation`, `RetrieveGameOperation`...) que traducen peticiones genéricas y controlan errores.
* **Adaptadores e Infraestructura (`software.ulpgc.chess.infrastructure` y `adapters`):**
  * *Entrada:* `JavalinContextInput` y `JavalinContextOutput` (conectan las rutas HTTP con el dominio).
  * *Salida:* `JsonGameCodec` (serialización JSON), `WebSocketRoomNotifier` (notificaciones push), `FileGameStore`, `FileRoomStore` y `MySqlGameStore` (persistencia).
  * *Arranque:* `Main` inyecta todas las piezas y levanta el servidor.

---

## Arquitectura Hexagonal Ligera del Frontend (`chess-client`)

El cliente separa la interfaz visual de la comunicación en red mediante un puerto de servicio, lo que permite probar la aplicación sin servidor:

* **Adaptadores de Entrada / UI (`software.ulpgc.chess.client.infrastructure.adapters.ui`):**
  * `LobbyFrame` (ventana principal, salas, relojes y chat), `ChessBoardPanel` (tablero interactivo), `HistoryReplayPanel` (visor de partidas pasadas), `MaterialSummary` y `ChessSoundPlayer`.
* **Casos de Uso de Interacción (`software.ulpgc.chess.client.architecture.usecases`):**
  * `CreateRoomUseCase`, `JoinRoomUseCase`, `ListRoomsUseCase`, `MakeMoveUseCase`, `OfferDrawUseCase`, `ResignUseCase`, `RematchUseCase`, `SendChatUseCase` y `SyncGameUseCase`. *(Incluye además `ChessAiEngine` en `architecture.ai` para el modo solitario contra la IA).*
* **Puerto de Servicio (`software.ulpgc.chess.client.architecture.ports`):**
  * `ChessServicePort`: interfaz que define todas las operaciones que la interfaz necesita pedirle al servidor.
* **Adaptadores de Salida y Arranque (`software.ulpgc.chess.client.infrastructure` y `adapters`):**
  * `HttpChessServiceAdapter`: implementación real que envía peticiones HTTP y escucha eventos por WebSocket.
  * `FakeChessServiceAdapter`: doble de prueba en memoria para ejecutar el cliente aislado con `--fake`.
  * `ClientMain`: elige el adaptador adecuado e inicia `LobbyFrame`.

## Modelo de Datos

El dominio utiliza entidades inmutables separadas de la capa de transporte JSON y de la persistencia:

* **Usuarios (Jugadores):** Se identifican mediante su alias de sesión (`String`: `whitePlayer`, `blackPlayer`), sin requerir registro previo ni almacenar datos personales. Al entrar en una sala se les asigna un bando (`Color.WHITE` para el creador y `Color.BLACK` para el invitado).
* **Salas (`Room`):** Agrupa a los participantes antes y durante la partida. Contiene el código único de sala (`String code`), el identificador de la partida activa (`String gameId`), los nombres de ambos jugadores (`whitePlayer`, `blackPlayer`) y el ritmo de reloj elegido (`TimeControl`).
* **Partidas (`Game`):** Representa el estado completo de un encuentro:
  * Identificador único (`String id`) y posición actual del tablero con turno y derechos de enroque/al paso (`Position`, `Board`).
  * Historial cronológico de jugadas (`List<Move>`) e historial de posiciones para detectar repeticiones.
  * Estado (`State`: `IN_PROGRESS` o `FINISHED`), resultado (`Result`: `NONE`, `WHITE_WINS`, `BLACK_WINS`, `DRAW`) y motivo de tablas (`DrawReason`).
  * Tiempos restantes de ambos jugadores en milisegundos, estado de ofertas de tablas/revancha y mensajes de chat (`List<ChatMessage>`).
* **Movimientos (`Move`):** Encapsula la casilla de origen (`Square from`), la casilla de destino (`Square to`), la pieza elegida en caso de coronación (`Piece.Type promotion`) y su representación en notación algebraica estándar (`String san`).

---

## Mecanismo para Conectar Usuarios

La conexión entre dos jugadores se resuelve mediante **salas con código único compartido** y un **listado público de salas abiertas**:

1. **Creación de sala:** El primer jugador introduce su nombre, selecciona el control de tiempo y pulsa **Crear Sala** (`POST /rooms`). El backend genera un código alfanumérico único de 6 caracteres (por ejemplo, `A4F9C2`), crea la partida inicial y asigna las piezas blancas al creador.
2. **Emparejamiento (dos vías disponibles):**
   * **Por código compartido:** El segundo jugador introduce directamente el código de 6 caracteres facilitado por su rival y pulsa **Unirse** (`POST /rooms/{code}/join`).
   * **Por lista de salas disponibles:** El segundo jugador pulsa **Listar Abiertas** (`GET /rooms`) para consultar las salas que aún esperan oponente, selecciona una en el desplegable y pulsa **Entrar en Seleccionada**.
3. **Sincronización en tiempo real:** Al unirse el segundo jugador, el servidor completa la sala con las piezas negras, inicia los relojes y notifica a ambos clientes a través del canal WebSocket (`/ws/rooms/{code}`), orientando automáticamente el tablero de cada usuario según su color.


## Ideas propias
Como ideas propias decidí añadir diversas cosas. Como una IA para jugar en su contra con un total de 3 dificultades distintas, diversos tiempos de juego incluyendo algunos donde se suman segundos al mover de forma similar al chess, 
un chat de juego, el valor de piezas que le sacas a tu rival y que piezas se han capturado. Todas estas mejoras son con el objetivo principal de acercar lo máximo posible la experiencia de juego a los motores de ajedrez online 
actuales con sus funcionalidades, haciendo a su vez que sea mucho más entretenido de utilizar frente a otro con opciones más sencillas.

## Capturas

## Creación de sala con 2 jugadores
<img width="1600" height="841" alt="image" src="https://github.com/user-attachments/assets/3593a68c-c9e2-4d42-9332-0a898f02b112" />

## Jugadas de prueba
<img width="1600" height="841" alt="image" src="https://github.com/user-attachments/assets/eb406420-e97e-4a4a-a327-208754b3edd8" />

## Jaque
<img width="1600" height="841" alt="image" src="https://github.com/user-attachments/assets/b3272c1a-93c7-4cfc-bb90-afcb5c62f854" />

## Oferta de tablas
<img width="1600" height="842" alt="image" src="https://github.com/user-attachments/assets/620642e3-fdbe-46d6-b572-e052a922d78f" />

## Tablas aceptadas
<img width="1600" height="849" alt="image" src="https://github.com/user-attachments/assets/d869ec02-0be1-47f0-88e2-ba346c20bc91" />

## Jugada con IA
<img width="1009" height="729" alt="image" src="https://github.com/user-attachments/assets/67200c1b-5bc5-4558-b810-c7cb64cc3700" />

## Revisión de partidas
<img width="1013" height="723" alt="image" src="https://github.com/user-attachments/assets/586f93b4-3b81-4528-90ec-1e7587a42ae4" />

## Pruebas
Se han implementado pruebas automatizadas con **JUnit 5** junto con comprobaciones manuales reproducibles: 
- **`ChessBackendTest` (`game-service`):** Verifica la creación y unión a salas, rechazo de salas llenas o inexistentes, 
validación de movimientos legales e ilegales según las reglas FIDE, control de turnos, detección de jaque mate, rendición, 
acuerdo de tablas y serialización/deserialización JSON con `JsonGameCodec`. 
- **`ChessClientTest` (`chess-client`):** Verifica los casos de uso de interacción del cliente 
(`CreateRoomUseCase`, `JoinRoomUseCase`, `MakeMoveUseCase`, `SendChatUseCase`, `SyncGameUseCase`) sustituyendo la red por el doble de prueba `FakeChessServiceAdapter`.
- **Comprobaciones manuales en ejecución distribuida:** Arranque independiente de `Main` y dos instancias simultáneas de `ClientMain` probando 
emparejamiento por código y lista, relojes Fischer, chat en tiempo real, revancha, modo solitario contra la IA y reproducción en **Histórico y Replay**.
