package it.polimi.ingsw.model.Card;

import it.polimi.ingsw.model.components.RotateDirection;

import java.io.Serializable;

/**
 * Represents the four cardinal directions (TOP, BOTTOM, LEFT, RIGHT) and provides methods to handle rotations.
 * Each direction can be rotated either clockwise or counterclockwise to determine the next respective direction.
 */
public enum Direction implements Serializable {
    TOP {
        public Direction rotateClockwise() {
            return Direction.RIGHT;
        }

        public Direction rotateCounterClockwise() {
            return Direction.LEFT;
        }
    },
    BOTTOM {
        public Direction rotateClockwise() {
            return Direction.LEFT;
        }

        public Direction rotateCounterClockwise() {
            return Direction.RIGHT;
        }
    },
    LEFT {
        public Direction rotateClockwise() {
            return Direction.TOP;
        }

        public Direction rotateCounterClockwise() {
            return Direction.BOTTOM;
        }
    },
    RIGHT {
        public Direction rotateClockwise() {
            return Direction.BOTTOM;
        }

        public Direction rotateCounterClockwise() {
            return Direction.TOP;
        }
    };

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * Rotates the current direction based on the specified rotation direction.
     *
     * @param direction the direction to rotate towards, either CLOCKWISE or COUNTERCLOCKWISE
     * @return the resulting Direction after applying the rotation
     */
    public Direction rotate(RotateDirection direction) {
        return switch (direction) {
            case CLOCKWISE -> rotateClockwise();
            case COUNTERCLOCKWISE -> rotateCounterClockwise();
        };
    }

    public Direction opposite() {
        return switch (this) {
            case TOP -> BOTTOM;
            case BOTTOM -> TOP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }

    abstract Direction rotateClockwise();

    abstract Direction rotateCounterClockwise();
}
