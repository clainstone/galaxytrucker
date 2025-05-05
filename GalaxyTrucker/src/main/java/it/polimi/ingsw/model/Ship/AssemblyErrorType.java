package it.polimi.ingsw.model.Ship;

import java.io.Serializable;

public enum AssemblyErrorType implements Serializable {
    CONNECTOR_MISMATCH,
    SMOOTH_ADJACENT_CONNECTOR,
    ENGINE_WRONG_DIRECTION,
    ENGINE_BLOCKED,
    CANNON_BLOCKED,
    SHIP_FRAGMENTED,
    OUT_OF_BOUNDS
    /*
    INVALID_ALIEN_CABIN, //se la cabina aliena non é connessa a nessuna cabina umana (viene gestito quando si aggiungono)
    EXCESS_ALIENS, //non ci possono essere piú alieni in una cabina(viene gestito quando si aggiungono)
    STARTER_CABIN_ALIEN, // non ci puó essere una cabina di partenza con un alieno(viene gestito quando si aggiungono)
    ALIEN_IN_CABIN_NOT_CONNECTED_TO_MODULE,//non posso mettere un alieno in una cabina per umani non connessa(viene gestito quando si aggiungono)
    TOO_MANY_HUMANS,//devi mettere per forza due umani in ogni cabina non connessa, tale errore viene lanciato anche se c'é un solo umano(viene gestito quando si aggiungono)
    INVALID_ALIEN_COLOR,//non puoi mettere un alieno in una cabina che é collegata ad un modulo vitale di colore diverso(viene gestito quando si aggiungono)
    MIXING_HUMANS_AND_ALIENS,//non puoi mettere insieme umani ed alieni(viene gestito quando si aggiungono)
    EMPTY_CABIN, //non ci possono essere cabine vuote(viene gestito quando si aggiungono)
    INVALID_ALIEN_NUMBERS,//non ci possono essere due alieni dello stesso colore, o piú di due alieni(viene gestito quando si aggiungono)
    TOO_MANY_ALIENS,//non ci possono essere piu di due alieni(viene gestito quando si aggiungono)
    GLOBAL_ALIEN_COUNTER//non ci possono due alieni dello stesso colore in tutta la nave(viene gestito quando si aggiungono)
*/
}
