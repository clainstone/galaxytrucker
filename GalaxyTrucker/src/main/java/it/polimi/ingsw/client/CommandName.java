package it.polimi.ingsw.client;

import java.io.Serializable;

public enum CommandName implements Serializable {

    /** Help command */
    H,

    /** Connect command */
    CONN,

    /** Select network */
    NET,

    /** Choose command */
    CHOOSE,

    /** Disconnect command */
    DIS,

    /** To start the game */
    START,

    /** Draw a covered tile */
    DC,

    /** Draw an uncovered tile */
    DU,

    /** Place rocket */
    PR,

    /** Peek pile */
    PP,

    /** Place a booked component */
    PBC,

    /** Remove */
    RM,

    /** Rotate */
    RT,

    /** Start the timer */
    TIMER,

    /** Check ship */
    CHECK,

    /** Place human */
    HUMAN,

    /** Place alien */
    AL,

    /** Stop */
    STOP,

    /** Set command */
    SET,

    /** Book component */
    BOOK,

    /** Discard pile */
    DP,

    /** Draw a card */
    D,

    /** Shuffle the deck */
    MIX,

    /** Move */
    MV,

    /** Activate cannon*/
    AC,

    /** Activate shield*/
    AS,

    /**Activate engine*/
    AE,

    /**Roll dice*/
    R,

    /**Calculate*/
    C,

    //Command used by the system
    CRASH,

    //Clears the screen
    CLEAR,

    //Show players in game
    P,

    //Reconnect command
    RECONN,

    //Early land
    Q,

    //Show uncovered tiles
    UN,

    //Show flight board
    BOARD,

    //debug
    SAVE,

    //debug
    LOAD,

    //debug
    GTF,

    //debug
    GTE,

    //Show ship
    SHIP
}