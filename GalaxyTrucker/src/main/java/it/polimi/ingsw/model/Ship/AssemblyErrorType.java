package it.polimi.ingsw.model.Ship;
//da commentare per bene
public enum AssemblyErrorType {
    CONNECTOR_MISMATCH,
    SMOOTH_ADJACENT_CONNECTOR,
    ENGINE_WRONG_DIRECTION,
    ENGINE_BLOCKED,
    CANNON_BLOCKED,
    SHIP_FRAGMENTED,
    OUT_OF_BOUNDS,
    INVALID_ALIEN_CABIN, //se la cabina aliena non é connessa a nessuna cabina umana
    EXCESS_ALIENS, //non ci possono essere piú alieni in una cabina
    STARTER_CABIN_ALIEN, // non ci puó essere una cabina di partenza con un alieno
    ALIEN_IN_CABIN_NOT_CONNECTED_TO_MODULE,//non posso mettere un alieno in una cabina per umani non connessa
    TOO_MANY_HUMANS,//devi mettere per forza due umani in ogni cabina non connessa, tale errore viene lanciato anche se c'é un solo umano
    INVALID_ALIEN_COLOR,//non puoi mettere un alieno in una cabina che é collegata ad un modulo vitale di colore diverso
    MIXING_HUMANS_AND_ALIENS,//non puoi mettere insieme umani ed alieni
    EMPTY_CABIN, //non ci possono essere cabine vuote
    INVALID_ALIEN_NUMBERS,//non ci possono essere due alieni dello stesso colore, o piú di due alieni
    TOO_MANY_ALIENS,//non ci possono essere piu di due alieni
    GLOBAL_ALIEN_COUNTER//non ci possono due alieni dello stesso colore in tutta la nave

}
