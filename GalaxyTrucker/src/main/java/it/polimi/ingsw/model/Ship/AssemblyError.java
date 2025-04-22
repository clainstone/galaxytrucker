package it.polimi.ingsw.model.Ship;

import it.polimi.ingsw.model.Components.ShipComponent;

/**
 * @deprecated
 */
public class AssemblyError {
    private AssemblyErrorType assemblyErrorType;
    private ShipComponent component;

    public AssemblyError(ShipComponent component) {
        this.component = component;
    }


    public AssemblyErrorType getAssemblyErrorType() {
        return assemblyErrorType;
    }


    //ha senso fare new AssemblyError(component) e poi fare getAssemblyErrorType() per ricevere l'errore del componente
    //in modo da rendere checkShip più semplice
}
