package br.com.framework;

import br.com.framework.core.Roteador;
import br.com.framework.core.Servidor;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Roteador roteador = new Roteador();

        System.out.println("Registrando controllers: ");
        roteador.registrar(new ContatoController());

        new Servidor(8080, roteador).iniciar();
    }
}