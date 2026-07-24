package org.uees.service.impl;
import org.uees.model.Cultivo;
import org.uees.service.CultivoServices;

public class CultivoServiceImpl implements CultivoServices {
    @Override
    public void avanzarDia(Cultivo cultivo, int dias) {
        int diasTranscurridos = cultivo.getDiasTranscurridos() + dias;
        cultivo.setDiasTranscurridos(diasTranscurridos);

    }

    @Override
    public boolean checkCosechar(Cultivo cultivo) {
        if (cultivo.getDiasTranscurridos() >=  cultivo.getDiasCosecha()){
            return true;
            }
            return false;
    }
}
