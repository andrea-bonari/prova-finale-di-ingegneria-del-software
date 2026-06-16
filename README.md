# Final Project of Software Engineering

Java implementation of a multiplayer stone-age board game, developed for the **Software Engineering** course (A.Y. 2025-2026) - Politecnico di Milano.

**Credits:** the original game, its rules and artwork where created and published by [**Cranio Creations**](https://www.craniocreations.it/). This repository is an 
unofficial academic reimplementation developed for a university course.

---

## Table of contents
- [Team components](#team)
- [Project requirements](#project-requirements)
- [Additional Features](#additional-features)
- [How to run from JARs](#how-to-run-from-jars)

---
## Team
- Bonari Andrea (10901914), andrea.bonari@mail.polimi.it
- Fumagalli Alessandro (), alessandrogiovanni.fumagalli.it
- Lamon Tommaso (10896350), tommaso.lamon@mail.polimi.it
- Testa Lorenzo (10896361), lorenzo.testa@mail.polimi.it

---

## Project requirements

|                     Requirements                    |   Voto   |
|-----------------------------------------------------|----------|
| Regole Semplificate + TUI + RMI o Socket            |    18    |
| Regole Complete + TUI + RMI o Socket                |    20    |
| Regole Complete + TUI + RMI o Socket + 1 FA         |    22    |
| Regole Complete + TUI + GUI + RMI o Socket + 1 FA   |    24    |
| Regole Complete + TUI + GUI + RMI + Socket + 1 FA   |    27    |
| Regole Complete + TUI + GUI + RMI + Socket + 2 FA   |    30    |
| Regole Complete + TUI + GUI + RMI + Socket + 3 FA   |    30L   |

---

## Additional features

| Features              | Implemented |
|-----------------------|:-----------:|
| Database              |     YES     |
| Multi-lobby           |     YES     |
| Client Disconnection  |     YES     |
| Server Persistence    |     NO      |

---

## How to run from JARs

### Prerequisites
For database connection, a reachable **MySQL** instance (database `mesosdb` on `localhost:3306`).

### Server

#### Server with default ports
```
java -jar MainServer.jar
```
The server automatically start both connectors on the default ports:
- **Socket (TCP):** 56789
- **RMI:** 1099

#### Server with custom port
```
java -jar MainServer.jar --socket-port <port> --rmi-port <port>
```
The server start connectors on provided ports. It uses the default port, if not provided.

After starting the connectors, the server initializes the database schema (if needed) and wait for the clients connections. To stop it cleanly, 
just interrupt it: a shutdown hook closes all active connections in an ordinary way.

After the startup sequence, server shows ip, and ports of both connectors, useful for client connection.

### Client
The client can be launched by passing parameters from the command line, or, if no arguments are provided, via interactive configuration menu.
```
java -jar MainClient.jar --connection <socket|rmi> --host <server-ip> --port <port> --gui|--tui
```

**Available options:**

| Flag                          | Description                                    |
|-------------------------------|------------------------------------------------|
| `--connection <socket\|rmi> ` | Transport typer to use                         |
| `--host <ip>`                 | Server IP address (IPv4 format)                |
| `--port <port>`               | Server port                                    |
| `--tui`                       | Start the client with the text-based interface |
| `--tui`                       | Start the client with the text-based interface |
| `-h, --help`                  | Show the help message                          |
