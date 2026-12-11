public class Camera {
    int numero;
    String tipologia;       //stanze famiglia, singole...
    String descrizione;
    String categoria;       //suite...

    public Camera () {}

    public Camera (int numero, String tipologia, String descrizione, String categoria) {
        this.numero = numero;
        this.tipologia = tipologia;
        this.descrizione = descrizione;
        this.categoria = categoria;
    }

    public int getNumero() {
        return this.numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getTipologia() {
        return this.tipologia;
    }

    public void setTipologia(String tipologia) {
        this.tipologia = tipologia;
    }

    public String getDescrizione() {
        return this.descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getCategoria() {
        return this.categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        return "Camera: " + getNumero() + 
        "\nTipologia: " + getTipologia() +
        "\nDescrizione: " + getDescrizione() +
        "\nCategoria: " + getCategoria();
    }

    
}