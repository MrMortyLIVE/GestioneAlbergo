import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.charset.StandardCharsets;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class lettoreDatabase {
    static final Path FILE = Path.of("database_alberghi.csv");
    static final Path LOCK_FILE = Path.of("database_alberghi.lock");
    static final String HEADER = "hotel,piano,numero_camera,tipologia,categoria,stato,servizi_extra";

    public lettoreDatabase() {}

    public List<DatiCamera> leggiAlbergo() throws IOException {
        List<DatiCamera> camere = new ArrayList<>();

        try (BufferedReader lettore = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            String intestazione = lettore.readLine();
            if (intestazione == null) {
                throw new IOException("Il file CSV è vuoto.");
            }
            if (intestazione.startsWith("\uFEFF")) {    //
                intestazione = intestazione.substring(1);
            }
            if (!HEADER.equals(intestazione)) {
                throw new IOException("Intestazione del file CSV non valida.");
            }

            String riga;
            int numeroRiga = 1;
            for (riga = lettore.readLine(); riga != null; riga = lettore.readLine()) {
                numeroRiga++;
                try {
                    DatiCamera camera = leggiCamera(riga);
                    camere.add(camera);
                }catch (IllegalArgumentException e) {
                    throw new IOException("Errore nella riga " + numeroRiga + ": " + e.getMessage(), e);
                }
            }
        }

        return camere;
    }

    public synchronized boolean prenotaCamera(DatiCamera cameraDaPrenotare) throws IOException {
        try (FileChannel lockChannel = FileChannel.open(
                LOCK_FILE, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                FileLock lock = lockChannel.lock()) {
            List<DatiCamera> camere = leggiAlbergo();
            int indiceCamera = -1;
            for (int i = 0; i < camere.size(); i++) {
                DatiCamera camera = camere.get(i);
                if (camera.getHotel().equals(cameraDaPrenotare.getHotel())
                        && camera.getPiano() == cameraDaPrenotare.getPiano()
                        && camera.getNumeroCamera() == cameraDaPrenotare.getNumeroCamera()) {
                    indiceCamera = i;
                    break;
                }
            }
            if (indiceCamera < 0 || !camere.get(indiceCamera).getStato().equals("LIBERA")) {
                return false;
            }

            Path fileAssoluto = FILE.toAbsolutePath();
            Path fileTemporaneo = Files.createTempFile(
                    fileAssoluto.getParent(), FILE.getFileName().toString(), ".tmp");
            try {
                try (BufferedWriter scrittore = Files.newBufferedWriter(fileTemporaneo, StandardCharsets.UTF_8)) {
                    scrittore.write(HEADER);
                    scrittore.newLine();
                    for (int i = 0; i < camere.size(); i++) {
                        DatiCamera camera = camere.get(i);
                        scrittore.write(csv(camera.getHotel()));
                        scrittore.write(",");
                        scrittore.write(Integer.toString(camera.getPiano()));
                        scrittore.write(",");
                        scrittore.write(Integer.toString(camera.getNumeroCamera()));
                        scrittore.write(",");
                        scrittore.write(csv(camera.getTipologia()));
                        scrittore.write(",");
                        scrittore.write(csv(camera.getCategoria()));
                        scrittore.write(",");
                        scrittore.write(i == indiceCamera ? "OCCUPATA" : camera.getStato());
                        scrittore.write(",");
                        scrittore.write(csv(String.join(";", camera.getServiziExtra())));
                        scrittore.newLine();
                    }
                }
                try {
                    Files.move(fileTemporaneo, fileAssoluto,
                            StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(fileTemporaneo, fileAssoluto, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(fileTemporaneo);
            }
            return true;
        }
    }

    private String csv(String valore) {
        if (valore.contains(",") || valore.contains("\"")
                || valore.contains("\n") || valore.contains("\r")) {
            return "\"" + valore.replace("\"", "\"\"") + "\"";
        }
        return valore;
    }

    private DatiCamera leggiCamera(String riga) {
        List<String> campi = separaCampi(riga);
        if (campi.size() != 7) {
            throw new IllegalArgumentException("sono richiesti 7 campi.");
        }

        String hotel = campoObbligatorio(campi.get(0), "hotel");
        int piano = leggiNumero(campi.get(1), "piano");
        int numeroCamera = leggiNumero(campi.get(2), "numero_camera");
        String tipologia = campoObbligatorio(campi.get(3), "tipologia");
        String categoria = campoObbligatorio(campi.get(4), "categoria");
        String stato = campoObbligatorio(campi.get(5), "stato").toUpperCase(Locale.ROOT);
        if (!stato.equals("LIBERA") && !stato.equals("OCCUPATA")) {
            throw new IllegalArgumentException("lo stato deve essere LIBERA oppure OCCUPATA.");
        }

        List<String> serviziExtra = new ArrayList<>();
        String servizi = campi.get(6).trim();
        if (!servizi.isEmpty()) {
            for (String servizio : servizi.split(";", -1)) {
                serviziExtra.add(campoObbligatorio(servizio, "servizi_extra"));
            }
        }

        return new DatiCamera(hotel, piano, numeroCamera, tipologia, categoria, stato, serviziExtra);
    }

    private List<String> separaCampi(String riga) {
        List<String> campi = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean traVirgolette = false;
        boolean virgoletteChiuse = false;

        for (int i = 0; i < riga.length(); i++) {
            char carattere = riga.charAt(i);
            if (traVirgolette) {
                if (carattere == '"' && i + 1 < riga.length() && riga.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else if (carattere == '"') {
                    traVirgolette = false;
                    virgoletteChiuse = true;
                } else {
                    campo.append(carattere);
                }
            } else if (carattere == ',') {
                campi.add(campo.toString());
                campo.setLength(0);
                virgoletteChiuse = false;
            } else if (carattere == '"' && campo.length() == 0 && !virgoletteChiuse) {
                traVirgolette = true;
            } else if (virgoletteChiuse) {
                throw new IllegalArgumentException("testo non valido dopo un campo tra virgolette.");
            } else {
                campo.append(carattere);
            }
        }

        if (traVirgolette) {
            throw new IllegalArgumentException("campo tra virgolette non terminato.");
        }

        campi.add(campo.toString());
        return campi;
    }

    private String campoObbligatorio(String valore, String nomeCampo) {
        String valorePulito = valore.trim();
        if (valorePulito.isEmpty()) {
            throw new IllegalArgumentException("il campo " + nomeCampo + " non può essere vuoto.");
        }
        return valorePulito;
    }

    private int leggiNumero(String valore, String nomeCampo) {
        try {
            return Integer.parseInt(campoObbligatorio(valore, nomeCampo));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("il campo " + nomeCampo + " deve essere un numero.", e);
        }
    }

    public static class DatiCamera {
        private final String hotel;
        private final int piano;
        private final int numeroCamera;
        private final String tipologia;
        private final String categoria;
        private final String stato;
        private final List<String> serviziExtra;

        public DatiCamera(String hotel, int piano, int numeroCamera, String tipologia,
                String categoria, String stato, List<String> serviziExtra) {
            this.hotel = hotel;
            this.piano = piano;
            this.numeroCamera = numeroCamera;
            this.tipologia = tipologia;
            this.categoria = categoria;
            this.stato = stato;
            this.serviziExtra = List.copyOf(serviziExtra);
        }

        public String getHotel() {
            return hotel;
        }

        public int getPiano() {
            return piano;
        }

        public int getNumeroCamera() {
            return numeroCamera;
        }

        public String getTipologia() {
            return tipologia;
        }

        public String getCategoria() {
            return categoria;
        }

        public String getStato() {
            return stato;
        }

        public List<String> getServiziExtra() {
            return serviziExtra;
        }


    }




}