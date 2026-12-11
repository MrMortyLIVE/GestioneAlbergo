import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GestioneAlbergo {

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Gestione Albergo");
        System.out.println("Inserisci i dettagli per la ricerca stanza:");

        System.out.print("Tipologia di stanza nei tuoi interessi(SGL, DUS, TPL, TWN, DBL, QUAD, FAM): ");
        String tipologia = scanner.nextLine().trim();

        System.out.print("Categoria della stanza nei tuoi interessi(Standard, Superior, Deluxe, Junior Suite, Suite): ");
        String categoria = scanner.nextLine().trim();

        boolean serviziExtra = leggiSiNo(scanner, "Interessato a dei servizi extra (si/no)? ");
        boolean colazione = leggiSiNo(scanner, "Interessato alla colazione (si/no)? ");
        boolean parcheggio = leggiSiNo(scanner, "Interessato al parcheggio (si/no)? ");

        lettoreDatabase lettore = new lettoreDatabase();
        List<lettoreDatabase.DatiCamera> camere = lettore.leggiAlbergo();
        List<lettoreDatabase.DatiCamera> stanzeCorrispondenti = new ArrayList<>();

        for (lettoreDatabase.DatiCamera camera : camere) {
            if (!camera.getStato().equalsIgnoreCase("LIBERA")) {
                continue;
            }
            if (!camera.getTipologia().equalsIgnoreCase(tipologia)
                    || !camera.getCategoria().equalsIgnoreCase(categoria)) {
                continue;
            }
            if (serviziExtra && camera.getServiziExtra().isEmpty()) {
                continue;
            }
            if (colazione && !haServizio(camera, "colazione")) {
                continue;
            }
            if (parcheggio && !haServizio(camera, "parcheggio")) {
                continue;
            }

            stanzeCorrispondenti.add(camera);
        }

        if (stanzeCorrispondenti.isEmpty()) {
            System.out.println("Nessuna camera libera corrisponde ai criteri di ricerca.");
            return;
        }

        System.out.println("\nLe stanze corrispondenti ai tuoi interessi sono:");
        for (int i = 0; i < stanzeCorrispondenti.size(); i++) {
            lettoreDatabase.DatiCamera camera = stanzeCorrispondenti.get(i);
            System.out.println("\n" + (i + 1) + ". Nell'hotel " + camera.getHotel()
                    + " al piano " + camera.getPiano()
                    + " la camera numero " + camera.getNumeroCamera()
                    + " " + camera.getTipologia()
                    + " " + camera.getCategoria()
                    + " " + camera.getStato());
            String servizi = camera.getServiziExtra().isEmpty()
                    ? "nessuno"
                    : String.join(", ", camera.getServiziExtra());
            System.out.println("   I servizi extra compresi con questa stanza/hotel sono: " + servizi);
        }

        int scelta = leggiSceltaStanza(scanner, stanzeCorrispondenti.size());
        lettoreDatabase.DatiCamera cameraScelta = stanzeCorrispondenti.get(scelta - 1);
        boolean usufruisceServiziExtra = false;
        if (!cameraScelta.getServiziExtra().isEmpty()) {
            usufruisceServiziExtra = leggiSiNo(scanner,
                    "La stanza contiene i servizi extra (" + String.join(", ", cameraScelta.getServiziExtra())
                            + "). Vuoi usufruirne (si/no)? ");
        }

        if (!lettore.prenotaCamera(cameraScelta)) {
            System.out.println("La stanza selezionata non è più disponibile. Effettua una nuova ricerca.");
            return;
        }
        System.out.println("La stanza è stata prenotata con successo."
                + (usufruisceServiziExtra ? " Hai scelto di usufruire dei servizi extra." : ""));
    }

    private static int leggiSceltaStanza(Scanner scanner, int numeroStanze) {
        while (true) {
            System.out.print("Quale di queste stanze vuoi prenotare? (inserisci un numero da 1 a "
                    + numeroStanze + "): ");
            String risposta = scanner.nextLine().trim();
            try {
                int scelta = Integer.parseInt(risposta);
                if (scelta >= 1 && scelta <= numeroStanze) {
                    return scelta;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Seleziona un numero presente nell'elenco.");
        }
    }

    private static boolean leggiSiNo(Scanner scanner, String domanda) {
        while (true) {
            System.out.print(domanda);
            String risposta = scanner.nextLine().trim();
            if (risposta.equalsIgnoreCase("si") || risposta.equalsIgnoreCase("sì")) {
                return true;
            }
            if (risposta.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Rispondi con si oppure no.");
        }
    }

    private static boolean haServizio(lettoreDatabase.DatiCamera camera, String servizioRichiesto) {
        for (String servizio : camera.getServiziExtra()) {
            if (servizio.equalsIgnoreCase(servizioRichiesto)) {
                return true;
            }
        }
        return false;
    }
}
