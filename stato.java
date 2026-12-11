public class stato {
    private boolean occupata;
    private String tempo_occupazione;

    public stato() {}

    public stato(boolean occupata, String tempo_occupazione) {
        this.occupata = occupata;
        this.tempo_occupazione = tempo_occupazione;
    }

    public boolean isOccupata() {
        return this.occupata;
    }

    public String getTempo_occupazione() {
        return this.tempo_occupazione;
    }

    public void setTempo_occupazione(String tempo_occupazione) {
        this.tempo_occupazione = tempo_occupazione;
    }

    public boolean getOccupata() {
        return this.occupata;
    }

    public void setOccupata(boolean occupata) {
        this.occupata = occupata;
    }

    @Override
    public String toString() {
        return "\nstato: " + getOccupata()
            + "\ntempo_occupazione: " + getTempo_occupazione();
    }

}
