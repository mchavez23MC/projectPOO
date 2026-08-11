package org.uees.model;

/**
 * El maiz premia dejarlo madurar mas alla de {@link #diasCosecha}: cada dia
 * extra suma un 20% del precio base, hasta un tope de 3 dias extra (60%).
 */
public class Maiz extends Cultivo {
    private static final long serialVersionUID = 1L;

    private static final double BONUS_POR_DIA_EXTRA = 0.20;
    private static final int TOPE_DIAS_EXTRA = 3;

    public Maiz() {
    }

    public Maiz(int diasCosecha, int diasTranscurridos, int precio) {
        super("Maiz", diasCosecha, diasTranscurridos, precio);
    }

    @Override
    public int calcularGanancia() {
        int diasExtra = Math.min(Math.max(0, diasTranscurridos - diasCosecha), TOPE_DIAS_EXTRA);
        int bonus = (int) (precio * BONUS_POR_DIA_EXTRA * diasExtra);
        return precio + bonus;
    }

    @Override
    public String getSprite() {
        return "maiz";
    }
}
