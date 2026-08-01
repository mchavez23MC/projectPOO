package org.uees.tiempo;

import java.io.Serializable;

public class Tiempo implements Serializable {
    private static final long serialVersionUID = 1L;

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
