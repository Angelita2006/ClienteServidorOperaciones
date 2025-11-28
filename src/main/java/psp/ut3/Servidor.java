package psp.ut3;

import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private final ServerSocket serverSocket;
    private final static ObjectMapper mapper = new ObjectMapper();
    private static int contador = 0;

    public Servidor() throws IOException {
        serverSocket = new ServerSocket(3001);
    }

    static void main() throws IOException {
        var servidor = new Servidor();
        servidor.lanzarServicio();
    }

    private void lanzarServicio() {
        while (true) {
            try {
                final Socket socket = serverSocket.accept();
                IO.println("Conectado el cliente "+socket.getInetAddress());
                Thread.ofVirtual().start(() -> {
                    atenderCliente(socket);
                });
            } catch (IOException e) {
                IO.println("Error: " + e.getMessage());
            }
        }
    }

    private void atenderCliente(Socket socket) {
        try (
                var br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                var pw = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        ) {
            contador++;
            var numeroCliente = contador;
            IO.println("Voy a enviar el numero del cliente: " + numeroCliente);
            pw.println(numeroCliente);

            var totalNumerosAProcesar = Integer.parseInt(br.readLine());
            IO.println("Voy a procesar %d números del cliente %d.".formatted(totalNumerosAProcesar, numeroCliente));
            var suma = 0;
            var producto = 1;

            while(totalNumerosAProcesar > 0) {
                var numero = Integer.parseInt(br.readLine());
                suma += numero;
                producto *= numero;
                totalNumerosAProcesar--;
            }
            pw.println(suma);
            IO.println("El servidor ha enviado la suma %d".formatted(suma));
            pw.println(producto);
            IO.println("El servidor ha enviado el producto %d".formatted(producto));
        } catch (IOException e) {
            IO.println("Error: " + e.getMessage());
        } finally{
            try {
                socket.close();
            } catch (IOException e) {
                IO.println("Servidor finalizado");
            }
        }
    }

    private void enviarNumero(PrintWriter pw, int numero) {
        var numeroEnviado = mapper.writeValueAsString(numero);
        pw.println(numeroEnviado);
        IO.println("He enviado " + numeroEnviado);
    }

    private int recibirNumero(BufferedReader br) throws IOException {
        return mapper.readValue(br.readLine(), Integer.class);
    }

}
