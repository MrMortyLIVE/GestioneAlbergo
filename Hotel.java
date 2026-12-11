
public class Hotel {
    String nome;
    String luogo;
    String descrizione;
    Camera camere[];

    public Hotel () {}

    public Hotel(String nome, String luogo, String descrizione, int numeroCamere) {
        this.nome = nome;
        this.luogo = luogo;
        this.descrizione = descrizione;
        this.camere = new Camera[numeroCamere];
    }

    public String getNome() {
        return this.nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLuogo() {
        return this.luogo;
    }

    public void setLuogo(String luogo) {
        this.luogo = luogo;
    }

    public String getDescrizione() {
        return this.descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    @Override
    public String toString() {
        return "Hotel: " + getNome() +
        "\nLuogo: " + getLuogo() +
        "\nDescrizione: " + getDescrizione();
    }

}