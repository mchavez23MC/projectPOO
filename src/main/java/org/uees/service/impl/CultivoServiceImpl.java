package org.uees.service.impl;
import org.uees.model.Cultivo;
import org.uees.service.CultivoServices;

public abstract class CultivoServiceImpl implements CultivoServices {
    @Override
    public void avanzarDia(Cultivo cultivo, int dias) {
        int diasTranscurridos = cultivo.getDiasTranscurridos() + dias;
        cultivo.setDiasTranscurridos(diasTranscurridos);

    }

    @Override
    public boolean checkCosechar(Cultivo cultivo) {
        return false;
    }
}
