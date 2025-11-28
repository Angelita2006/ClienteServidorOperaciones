package psp.ut3;

import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;
import java.net.UnknownHostException;

public class Cliente {

    private final static ObjectMapper mapper = new ObjectMapper();

    static void main() {
        try (var socket = new Socket("localhost", 3001);) {

            var br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            var pw = new PrintWriter(socket.getOutputStream(), true);

            var numeroCliente = Integer.parseInt(br.readLine());
            IO.println("Soy el cliente número %d.".formatted(numeroCliente));

            var totalNumerosAEnviar = Integer.parseInt(IO.readln("¿Cuántos números quieres procesar? "));
            pw.println(totalNumerosAEnviar);

            while (totalNumerosAEnviar > 0) {
                var numero = Integer.parseInt(IO.readln("Introduce un número: "));
                pw.println(numero);
                totalNumerosAEnviar--;
            }

            IO.println("El servidor ha procesado los números y ha generado la suma: %d".formatted(Integer.parseInt(br.readLine())));
            IO.println("El servidor ha procesado los números y ha generado el producto: %d".formatted(Integer.parseInt(br.readLine())));

        } catch (IOException e) {
            IO.println("Ha ocurrido un error: " + e.getMessage());
        }
    }

    private static void enviarNumero(PrintWriter pw, int numero) {
        var numeroEnviado = mapper.writeValueAsString(numero);
        pw.println(numeroEnviado);
        IO.println("He enviado " + numeroEnviado);
    }

    private static int recibirNumero(BufferedReader br) throws IOException {
        return mapper.readValue(br.readLine(), Integer.class);
    }

}
