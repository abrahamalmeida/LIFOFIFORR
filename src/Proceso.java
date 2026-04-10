
    public class Proceso {
    String nombre;
    int ti, t, tRestante, tf, T, E;
    double I;

    public Proceso(String nombre, int ti, int t) {
        this.nombre = nombre;
        this.ti = ti;
        this.t = t;
        this.tRestante = t;
    }

    public void calcularMetricas() {
        this.T = this.tf - this.ti;
        this.E = this.T - this.t;
        this.I = (this.T == 0) ? 0 : (double) this.t / this.T;
    }

    public void reset() {
        this.tRestante = t;
        this.tf = 0; this.T = 0; this.E = 0; this.I = 0;
    }
}