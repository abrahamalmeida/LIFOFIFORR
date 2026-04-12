
import java.util.*;
import java.io.*;

public class Simulador {

    public static String ejecutarAlgoritmo(String tipo, List<Proceso> lista, int Q) {
        long inicioTime = System.nanoTime(); // Para saber cuanto tarda en procesar
        int clk = 0;
        StringBuilder sb = new StringBuilder("--- RESULTADOS " + tipo + " ---\n");

        // Logica para FIFO
        if (tipo.equals("FIFO")) {
            lista.sort(Comparator.comparingInt(p -> p.ti)); // Se ordena por orden de llegada
            for (Proceso p : lista) {
                if (clk < p.ti) clk = p.ti;
                p.tf = clk + p.t;
                clk = p.tf;
                p.calcularMetricas();
            }

            // Logica para LIFO
        } else if (tipo.equals("LIFO")) {
            List<Proceso> copia = new ArrayList<>(lista);
            lista.clear();
            while (!copia.isEmpty()) {
                final int c = clk;
                Proceso sel = copia.stream().filter(p -> p.ti <= c)
                        .max(Comparator.comparingInt(p -> p.ti)).orElse(null);
                if (sel == null) { clk++; continue; }
                sel.tf = clk + sel.t;
                clk = sel.tf;
                sel.calcularMetricas();
                lista.add(sel);
                copia.remove(sel);
            }

            // Logica para Round Robin
        } else if (tipo.equals("RR")) {
            Queue<Proceso> cola = new LinkedList<>();
            List<Proceso> copia = new ArrayList<>(lista);
            copia.sort(Comparator.comparingInt(p -> p.ti));
            lista.clear();
            while (!copia.isEmpty() || !cola.isEmpty()) {
                Iterator<Proceso> it = copia.iterator();
                while (it.hasNext()) { Proceso p = it.next(); if (p.ti <= clk) { cola.add(p); it.remove(); } }
                if (cola.isEmpty()) { clk++; continue; }
                Proceso p = cola.poll();
                int exec = Math.min(p.tRestante, Q);
                p.tRestante -= exec; clk += exec;
                it = copia.iterator();
                while (it.hasNext()) { Proceso p2 = it.next(); if (p2.ti <= clk) { cola.add(p2); it.remove(); } }
                if (p.tRestante > 0) cola.add(p);
                else { p.tf = clk; p.calcularMetricas(); lista.add(p); }
            }
        }

        // Se calcula cuanto tiempo le tomo a la PC hacer la simulacion
        long finTime = System.nanoTime();
        double tiempoEjecucionMs = (finTime - inicioTime) / 1e6;

        lista.sort(Comparator.comparing(p -> p.nombre));

        // Armamos el reporte con los resultados y sus promedios
        double sumT = 0, sumE = 0, sumI = 0;
        for (Proceso p : lista) {
            sb.append(String.format("ID: %s | tf: %d | T: %d | E: %d | I: %.2f\n", p.nombre, p.tf, p.T, p.E, p.I));
            sumT += p.T; sumE += p.E; sumI += p.I;
        }
        sb.append(String.format("\nPROMEDIOS: T: %.2f | E: %.2f | I: %.2f\n", sumT/lista.size(), sumE/lista.size(), sumI/lista.size()));
        sb.append("TIEMPO DE COMPUTO: ").append(tiempoEjecucionMs).append(" ms\n\n");

        return sb.toString();


    }

    // Metodo para sacar el promedio de I y comparar quien gano
    public static double obtenerPromedioI(List<Proceso> lista) {
        double sumI = 0;
        for (Proceso p : lista) sumI += p.I;
        return sumI / lista.size();
    }
}