# Progetto Finale di Ingegneria del Software

Implementazione in Java di un gioco da tavolo multiplayer ambientato nell'Età della Pietra, sviluppato per il corso di **Ingegneria del Software** (A.A. 2025-2026) — Politecnico di Milano.

**Crediti:** il gioco originale, le sue regole e le illustrazioni sono stati creati e pubblicati da [**Cranio Creations**](https://www.craniocreations.it/). Questo repository è una reimplementazione accademica non ufficiale, sviluppata nell'ambito di un corso universitario.

**Voto finale: 30 e Lode**

Per motivi di pulizia e leggibilità del repository, il codice sorgente è stato alterato dopo la consegna del progetto. Alcune classi sono state riorganizzate, rinominate o rimosse, ma il funzionamento del progetto rimane invariato. Per consultare la versione consegnata del progetto, fare riferimento al branch `submission`.

---

## Indice

* [Note legali](#note-legali)
* [Panoramica del progetto](#panoramica-del-progetto)
* [Caratteristiche principali](#caratteristiche-principali)
* [Componenti del team](#team)
* [Requisiti del progetto](#requisiti-del-progetto)
* [Funzionalità aggiuntive](#funzionalità-aggiuntive)
* [Come eseguire il progetto tramite JAR](#come-eseguire-il-progetto-tramite-jar)

---

## Note legali
Questa repository contiene una reimplementazione accademica del gioco da tavolo **Mesos**, esso è un marchio registrato di **Cranio Creations**. Tutti i diritti relativi al gioco originale, alle sue regole e alle illustrazioni appartengono a **Cranio Creations**. Questo progetto è stato sviluppato esclusivamente per scopi accademici e non ha alcuna finalità commerciale.

Pertanto, questo repository è privo degli asset originali del gioco, come le immagini e le illustrazioni. Gli utenti interessati a sperimentare il gioco originale sono incoraggiati a visitare il sito ufficiale di **Cranio Creations**.

## Panoramica del progetto

Questo repository contiene la versione digitale del gioco da tavolo **Mesos**, sviluppata come Progetto Finale per il corso di Ingegneria del Software del Politecnico di Milano (A.A. 2025/2026).

In Mesos, i giocatori assumono il ruolo di un capo tribù e devono guidare strategicamente il proprio popolo per farlo crescere, adattarsi e prosperare agli albori dell'umanità. Posizionando i propri totem, scegliendo le carte e pianificando ogni mossa, gli utenti possono interagire con il gioco e viverne l'esperienza anche in formato digitale.

### Caratteristiche principali

* **Doppia interfaccia:** completamente giocabile sia tramite un'interfaccia utente testuale (TUI) sia tramite un'interfaccia grafica (GUI) basata su JavaFX.
* **Networking:** architettura client-server che supporta partite concorrenti tramite i protocolli TCP (Socket) e RMI.
* **Architettura e testing:** sviluppato interamente in Java seguendo i principali design pattern software (MVC, Singleton, Strategy e altri). Il codice garantisce affidabilità grazie a un'ampia suite di test JUnit e a test di integrazione.
* **Database:** i dati raccolti dalle partite vengono utilizzati per creare una classifica, mostrata agli utenti.
* **Architettura multi-lobby:** è possibile giocare contemporaneamente più partite.
* **Fault tolerance e resilienza:** il sistema è progettato per gestire disconnessioni impreviste dei client senza interrompere le partite in corso. Gli altri giocatori possono continuare a giocare senza interruzioni e gli utenti disconnessi possono riconnettersi e riprendere la propria partita.

---

## Team

* Bonari Andrea (10901914)
* Fumagalli Alessandro (10937843)
* Lamon Tommaso (10896350)
* Testa Lorenzo (10896361)

---

## Requisiti del progetto

| Requisiti                                         | Punteggio |
| ------------------------------------------------- | :-------: |
| Regole semplificate + TUI + RMI o Socket          |     18    |
| Regole complete + TUI + RMI o Socket              |     20    |
| Regole complete + TUI + RMI o Socket + 1 FA       |     22    |
| Regole complete + TUI + GUI + RMI o Socket + 1 FA |     24    |
| Regole complete + TUI + GUI + RMI + Socket + 1 FA |     27    |
| Regole complete + TUI + GUI + RMI + Socket + 2 FA |     30    |
| Regole complete + TUI + GUI + RMI + Socket + 3 FA |    30L    |

---

## Funzionalità aggiuntive

| Funzionalità              | Implementata |
| ------------------------- | :----------: |
| Database                  |      SÌ      |
| Multi-lobby               |      SÌ      |
| Disconnessione del client |      SÌ      |
| Persistenza del server    |      NO      |

---

## Come eseguire il progetto tramite JAR

### Prerequisiti

Per la connessione al database è necessaria un'istanza **MySQL** raggiungibile (database `mesosdb` su `localhost:3306`).

### Server

#### Server con porte predefinite

```bash
java -jar MainServer.jar
```

Il server avvia automaticamente entrambi i connettori sulle porte predefinite:

* **Socket (TCP):** 56789
* **RMI:** 1099

#### Configurazione del database

Per configurare il database è necessario creare un database MySQL chiamato `mesosdb` e un utente con le seguenti credenziali:

* **Utente:** `root`
* **Password:** non impostata

Per comodità, viene fornito un file `docker-compose.yml` preconfigurato. È possibile avviare il database con:

```bash
cd Mesos
docker compose up # avvia il DB, premere CTRL + C per uscire
```

Per eseguire il database in background:

```bash
cd Mesos
docker compose up -d # avvia il DB
docker compose down # arresta il DB
```

Viene inoltre fornito un dump pre-caricato con alcuni dati di test, importabile con:

```bash
mysql -u root -p mesosdb < "deliverables/final/dump/mesos db dump.sql" # MySQL nativo
docker exec -i mesos_db mysql -u root -p mesosdb < "deliverables/final/dump/mesos db dump.sql" # Con Docker
```

#### Server con porte personalizzate

```bash
java -jar MainServer.jar --socket-port <porta> --rmi-port <porta>
```

Il server avvia i connettori sulle porte specificate. Se una porta non viene indicata, viene utilizzata quella predefinita.

Dopo aver avviato i connettori, il server inizializza lo schema del database, se necessario, e rimane in attesa delle connessioni dei client. Per arrestarlo correttamente è sufficiente interrompere il processo: uno **shutdown hook** chiude normalmente tutte le connessioni attive.

Al termine della fase di avvio, il server mostra l'indirizzo IP e le porte di entrambi i connettori, utili per la connessione dei client.

### Client

Il client può essere avviato passando i parametri tramite la riga di comando oppure, se non vengono forniti argomenti, attraverso un menu di configurazione interattivo.

```bash
java -jar MainClient.jar --connection <socket|rmi> --host <server-ip> --port <porta> --gui|--tui
```

**Opzioni disponibili:**

| Flag                         | Descrizione                                |
| ---------------------------- | ------------------------------------------ |
| `--connection <socket\|rmi>` | Tipo di trasporto da utilizzare            |
| `--host <ip>`                | Indirizzo IP del server (formato IPv4)     |
| `--port <porta>`             | Porta del server                           |
| `--tui`                      | Avvia il client con l'interfaccia testuale |
| `--gui`                      | Avvia il client con l'interfaccia grafica  |
| `-h, --help`                 | Mostra il messaggio di aiuto               |
