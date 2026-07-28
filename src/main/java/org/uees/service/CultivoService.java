package org.uees.service;

import org.uees.model.Cultivo;

public interface CultivoServices {
    void avanzarDia(Cultivo cultivo, int dias);
    boolean checkCosechar(Cultivo cultivo);
}
