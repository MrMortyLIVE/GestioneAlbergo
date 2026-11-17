package com.albergo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class gestioneAlbergo {

    public static void main(String[] args) {

    }

    public static List<String> lettura_file() {

        List<String> lista_alberghi = new ArrayList<>();

        try (BufferedReader leggo = new BufferedReader(
                new FileReader("alberghi.txt"))) {

            String riga;

            while ((riga = leggo.readLine()) != null) {
                lista_alberghi.add(riga);
            }

        } catch (IOException e) {
            System.out.println("Errore nella lettura del file");
        }

        return lista_alberghi;
    }
}
