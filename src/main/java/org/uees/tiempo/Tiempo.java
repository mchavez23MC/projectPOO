package org.uees.tiempo;

public class Tiempo {
    private int dias;

    public Tiempo(int dias) {
        this.dias = dias;
    }
    public Tiempo() {
        this.dias = 0;
    }

    public void adelantarTiempo(int diasAdelantar){
        dias += diasAdelantar;
    }

    public void reiniciar(){
        dias = 0;
    }

    public int getDias() {
        return dias;
    }

    public void setDias(int dias) {
        this.dias = dias;
    }
}
