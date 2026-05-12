package br.com.framework.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Servidor {

    private final int porta;
    private final Roteador roteador;
    private final ExecutorService pool = Executors.newFixedThreadPool(10);

    public Servidor(int porta, Roteador roteador) {
        this.porta = porta;
        this.roteador = roteador;
    }

    public void iniciar() throws IOException {
        ServerSocket serverSocket = new ServerSocket(porta);
        System.out.println("\nServidor rodando em http://localhost:" + porta);

        while (true) {
            Socket socket = serverSocket.accept();
            pool.execute(() -> atender(socket));
        }
    }

    private void atender(Socket socket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream())) {
            HttpRequest req = HttpRequest.parse(reader);
            HttpResponse resp = roteador.processar(req);

            writer.print(resp.build());
            writer.flush();
        } catch (IOException e) {
            System.out.println("Erro na conexão: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
