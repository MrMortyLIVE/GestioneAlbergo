# GestioneAlbergo

Gestione delle prenotazioni delle camere di più hotel, con i dati salvati in un file CSV.
Per ogni camera il sistema indica se è **libera** o **occupata**.

> **Stato:** in sviluppo. La specifica funzionale e un file CSV di esempio sono pronti; il codice Python è in lavorazione.

## Funzionalità

- Lettura e scrittura delle camere da file CSV.
- Gestione di più hotel nello stesso file.
- Consultazione delle camere libere o occupate, con filtri per hotel, piano, tipologia, categoria e stato.
- Prenotazione di una camera libera, con aggiornamento automatico del CSV.
- Check-out: la camera torna libera.
- Controlli: una camera occupata non può essere prenotata, il numero di camera è unico per hotel, i campi obbligatori non possono essere vuoti.

## Formato del file CSV

Una riga per camera. Il piano precede il numero di camera.

```csv
hotel,piano,numero_camera,tipologia,categoria,stato,servizi_extra
Hotel Roma,1,101,DUS,Superior,OCCUPATA,colazione
Hotel Roma,1,102,TPL,Suite,LIBERA,colazione;parcheggio
```

| Colonna | Descrizione |
|---|---|
| `hotel` | Nome dell'hotel |
| `piano` | Numero del piano |
| `numero_camera` | Numero della camera |
| `tipologia` | Codice per numero di ospiti e letti (vedi sotto) |
| `categoria` | Livello di spazio, comfort e servizi (vedi sotto) |
| `stato` | `LIBERA` oppure `OCCUPATA` |
| `servizi_extra` | Servizi aggiuntivi separati da `;`, anche vuoto |

Il file è in UTF-8 con intestazione nella prima riga. Un esempio da 500 righe è in [`gestione_albergo_500.csv`](gestione_albergo_500.csv).

### Tipologie (numero di ospiti e letti)

| Codice | Nome | Descrizione |
|---|---|---|
| `SGL` | Singola | 1 persona, letto singolo |
| `DUS` | Doppia uso singola | Doppia o matrimoniale per 1 ospite |
| `DBL` | Matrimoniale | 2 persone, letto matrimoniale |
| `TWN` | Twin | 2 persone, due letti singoli |
| `TPL` | Tripla | 3 persone |
| `QUAD` | Quadrupla | 4 persone |
| `FAM` | Family / Comunicanti | Famiglie o gruppi, spazi ampi o camere collegate |

### Categorie (spazio, comfort e servizi)

`Standard`, `Superior`, `Deluxe`, `Junior Suite`, `Suite`

Ogni camera ha una tipologia e una categoria, combinabili tra loro (es. `DBL` + `Deluxe`).

## Requisiti

- Python 3.10 o superiore.
- Solo libreria standard (modulo `csv`). Non sono previste dipendenze esterne.

## Utilizzo

Le istruzioni d'uso saranno aggiunte con la prima versione eseguibile. Il flusso previsto è:

1. Scegliere l'hotel.
2. Indicare il numero di ospiti e la tipologia, poi la categoria.
3. Selezionare eventuali servizi extra (colazione, parcheggio).
4. Confermare: la camera viene assegnata e il CSV aggiornato.

## Punti aperti

- Date di soggiorno (check-in e check-out), da aggiungere al CSV.
- Dati dell'ospite (nome, contatto), se devono essere registrati.
- Prezzi e fatturazione, se previsti.

## Licenza

Da definire.
