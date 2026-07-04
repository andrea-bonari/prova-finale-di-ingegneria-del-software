# Final Project of Software Engineering

Java implementation of a multiplayer stone-age board game, developed for the **Software Engineering** course (A.Y. 2025-2026) - Politecnico di Milano.

**Credits:** the original game, its rules and artwork where created and published by [**Cranio Creations**](https://www.craniocreations.it/). This repository is an 
unofficial academic reimplementation developed for a university course.

Final mark: 30 cum Laude

---

## Table of contents
- [Project Overview](#project-overview)
- [Key Features](#key-features)
- [Team components](#team)
- [Project requirements](#project-requirements)
- [Additional Features](#additional-features)
- [How to run from JARs](#how-to-run-from-jars)

---
## Project Overview
This repository contains the digital reimagining of the board game **Mesos**, developed as the Final Project for the Software Engineering course at Politecnico di Milano (A.Y. 2025/2026).
In Mesos, players step into the shoes of a tribal leader, strategically guiding their people to grow, adapt, and prosper during the dawn of humanity. By placing their totems, picking cards, and planning every move, users can interact with the game and experience it also digitally.

### Key features
- **Dual Interface:** Fully playable via both a Textual User Interface (TUI) and a Graphical User Interface (GUI) powered by JavaFX.
- **Networking:** Client-server architecture supporting concurrent play through both TCP (Socket) and RMI protocols.
- **Architecture & Testing:** Developed entirely in Java following standard software design patterns (MVC, Singleton, Strategy, and more...). The codebase ensures reliability through extensive JUnit testing and integration checks.
- **Database:** Data collected from all games played, creating a leaderboard and prompting it to the users.
- **Multi-lobby architecture:** Multiple games can be played concurrently.
- **Fault-Tolerance & Resilience:** Designed to handle unexpected client disconnections without halting active matches. Other players can continue playing seamlessly, and disconnected users can reconnect and resume their game.
---
## Team
- Bonari Andrea (10901914), andrea.bonari@mail.polimi.it
- Fumagalli Alessandro (10937843), alessandrogiovanni.fumagalli@mail.polimi.it
- Lamon Tommaso (10896350), tommaso.lamon@mail.polimi.it
- Testa Lorenzo (10896361), lorenzo.testa@mail.polimi.it

---

## Project requirements

| Requirements                                     |     |
|--------------------------------------------------|:---:|
| Simplified Rules + TUI + RMI o Socket            | 18  |
| Complete Rules + TUI + RMI o Socket              | 20  |
| Complete Rules + TUI + RMI o Socket + 1 FA       | 22  |
| Complete Rules + TUI + GUI + RMI o Socket + 1 FA | 24  |
| Complete Rules + TUI + GUI + RMI + Socket + 1 FA | 27  |
| Complete Rules + TUI + GUI + RMI + Socket + 2 FA | 30  |
| Complete Rules + TUI + GUI + RMI + Socket + 3 FA | 30L |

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

#### Database setup
To setup the database, you need to create a Mysql database named `mesosdb` and a user with the following credentials:
- **User**: `root`
- **Password**: unset

We also provide a pre-configured docker-compose.yml file for convenience, you can run the database with:

```sh
cd Mesos
docker compose up # runs the DB, press CTRL + C to exit
```

If you want to run the database in background you can use:

```sh
cd Mesos
docker compose up -d # Runs the DB
docker compose down # Shuts down the DB
```

We provide a dump pre loaded with some test data, importable with:
```sh
mysql -u root -p mesosdb < "deliverables/final/dump/mesos db dump.sql" # Native Mysql
docker exec -i mesos_db mysql -u root -p mesosdb < "deliverables/final/dump/mesos db dump.sql" # With docker
```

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
