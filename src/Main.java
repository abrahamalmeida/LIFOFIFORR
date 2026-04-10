import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        String archivoEntrada = "datos.csv";
        String archivoSalida = "resultados.txt";
        List<Proceso> listaOriginal = new ArrayList<>();
        Scanner sc = new Scanner(System.in);

        try (BufferedReader br = new BufferedReader(new FileReader(archivoEntrada))) {
            // Leemos el archivo y cargamos la lista
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] d = linea.split(",");
                // Trim para limpiar espacios y parseInt para convertir a numero
                listaOriginal.add(new Proceso(d[0].trim(),
                        Integer.parseInt(d[1].trim()),
                        Integer.parseInt(d[2].trim())));
            }

            System.out.println("[+] Archivo '" + archivoEntrada + "' cargado exitosamente.");
            System.out.println("[+] Se encontraron " + listaOriginal.size() + " procesos.");

            // Pedimos el Quantum (Q) por teclado
            System.out.print("\n>>> Ingrese el valor del Quantum (Q) para Round Robin: ");
            int quantum = sc.nextInt();

            StringBuilder reporte = new StringBuilder("REPORTE DE SIMULACION DE PROCESOS\n");
            reporte.append("Configuracion del Quantum = ").append(quantum).append("\n\n");

            // 3. Ejecutamos los metodos (Cada uno con su propia copia de la lista)

            // FIFO
            List<Proceso> listaFIFO = clonarLista(listaOriginal);
            reporte.append(Simulador.ejecutarAlgoritmo("FIFO", listaFIFO, quantum));
            double iFIFO = obtenerPromedioI(listaFIFO);

            // LIFO
            List<Proceso> listaLIFO = clonarLista(listaOriginal);
            reporte.append(Simulador.ejecutarAlgoritmo("LIFO", listaLIFO, quantum));
            double iLIFO = obtenerPromedioI(listaLIFO);

            // ROUND ROBIN
            List<Proceso> listaRR = clonarLista(listaOriginal);
            reporte.append(Simulador.ejecutarAlgoritmo("RR", listaRR, quantum));
            double iRR = obtenerPromedioI(listaRR);

            // 4. Logica del ganador (Comparamos los promedios I)
            String ganador;
            double mejorI;

            if (iFIFO >= iLIFO && iFIFO >= iRR) {
                ganador = "FIFO";
                mejorI = iFIFO;
            } else if (iLIFO >= iRR) {
                ganador = "LIFO";
                mejorI = iLIFO;
            } else {
                ganador = "Round Robin";
                mejorI = iRR;
            }

            String veredicto = "\n\n" +
                    "VEREDICTO FINAL: EL MEJOR ALGORITMO ES " + ganador + "\n" +
                    "CON UN INDICE DE SERVICIO PROMEDIO DE: " + String.format("%.2f", mejorI) + "\n" +
                                "\n\n";

            reporte.append(veredicto);

            // Exportar resultados al archivo .txt
            try (PrintWriter pw = new PrintWriter(new FileWriter(archivoSalida))) {
                pw.print(reporte.toString());
            }

            // Mostrar el ganador en la consola al terminar
            System.out.println(veredicto);
            System.out.println("\n[!] Resultados guardados en: " + archivoSalida);

        } catch (FileNotFoundException e) {
            System.out.println("Error: No se encontro el archivo '" + archivoEntrada + "'.");
        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Error: Debe ingresar un numero entero para el Quantum.");
        } finally {
            sc.close();
        }
    }

    // Metodo para copiar la lista y que un algoritmo no modifique los datos del otro
    private static List<Proceso> clonarLista(List<Proceso> original) {
        List<Proceso> copia = new ArrayList<>();
        for (Proceso p : original) {
            copia.add(new Proceso(p.nombre, p.ti, p.t));
        }
        return copia;
    }

    // Metodo para calcular el promedio de I facilmente
    private static double obtenerPromedioI(List<Proceso> lista) {
        double suma = 0;
        for (Proceso p : lista) suma += p.I;
        return lista.isEmpty() ? 0 : suma / lista.size();
    }
}