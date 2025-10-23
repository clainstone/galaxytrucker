package it.polimi.ingsw.model.components;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.client.tui.PrintVisitor;
import it.polimi.ingsw.exceptions.BusyException;
import it.polimi.ingsw.exceptions.InvalidIndexException;
import it.polimi.ingsw.model.DtoTransformingCloneable;
import it.polimi.ingsw.model.Goods.Goods;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * @author Giosia Pacilli
 */
public class CargoBay extends ShipComponent implements Serializable, DtoTransformingCloneable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final static Logger logger = LogManager.getLogger(CargoBay.class);
    /**
     * This attribute is used to specify if this is the red cargo bay or the normal one
     */
    @JsonProperty("type")
    private CargoHoldType type;
    private ArrayList<Goods> goods;
    private int capacity;

/*================================CONSTRUCTORS AREA==================================*/
    /**
     * Default constructor
     */
    public CargoBay() {
    }

    /**
     * class constructor
     *
     * @param north    North side of the component
     * @param south    South side of the component
     * @param east     East side of the component
     * @param west     West side of the component
     * @param capacity capacity of the cargo to hold goods
     */
    public CargoBay(Side north, Side south, Side east, Side west, CargoHoldType type, int capacity) {
        super(north, south, east, west);
        this.type = type;
        this.capacity = capacity;
        this.goods = new ArrayList<>();
        this.setLoadType(LoadType.GOODS);
    }

/*================================PUBBLIC METHODS AREA==================================*/
    /**
     * this method checks if the cargo contains goods or not
     *
     * @param good
     * @return goods.contains(good) true if it does, false if it doesn't
     */
    public boolean containsGoods(Goods good) {
        return goods.contains(good);
    }

    /**
     * Adds a goods object to the cargo bay if there's available capacity.
     *
     * @param good the goods object to be added to the cargo bay
     * @throws BusyException if the cargo bay is already full
     */
    public void addGoods(Goods good) throws BusyException {
        if (goods == null) goods = new ArrayList<>();
        if ((goods.size() < this.capacity)) {
            this.goods.add(good);
        } else throw new BusyException("This cargo bay is full");
    }

    public Goods removeGoods(int index) throws InvalidIndexException {
        if (goods == null) goods = new ArrayList<>();
        if ((index < 0) || (index >= this.goods.size())) throw new InvalidIndexException("Index out of bounds");
        return goods.remove(index);
    }

    /**
     * getter of gooods
     *
     * @param index
     * @return good
     * @throws IndexOutOfBoundsException
     */
    public Goods getGood(int index) throws IndexOutOfBoundsException {
        return goods.get(index);
    }

    /**
     * Resets the state of the cargo bay by clearing its contents.
     */
    public void reset() {
        this.goods = new ArrayList<>();
    }

    public void removeGoods(Goods good) {
        if (!goods.contains(good)) throw new RuntimeException("Goods not found");
        goods.remove(good);
    }

/*================================GETTERS AREA==================================*/
    /**
     * Retrieves the maximum capacity of this cargo bay.
     *
     * @return the capacity of the cargo bay as an integer
     */
    public int getCapacity() {
        return this.capacity;
    }

    @JsonIgnore
    public boolean isEmpty() {
        if (this.goods == null) return true;
        return this.goods.isEmpty();

    }

    /**
     * getter of Cargo Hold type
     *
     * @return type
     */
    public CargoHoldType getCargoHoldType() {
        return type;
    }

    /**
     * setter of Goods
     *
     * @return goods
     */
    public ArrayList<Goods> getGoods() {
        return this.goods;
    }

//*================================SETTERS AREA==================================*/
    /**
     * setter of the cargo's capacity
     *
     * @param capacity
     */
    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    /**
     * setter of the Cargo Hold Type
     *
     * @param type
     */
    public void setCargoHoldType(CargoHoldType type) {
        this.type = type;
    }

    /**
     * setter of Goods
     *
     * @param goods
     */
    public void setGoods(ArrayList<Goods> goods) {
        this.goods = new ArrayList<>(goods);
    }

/*================================OVERRIDDEN METHODS AREA==================================*/
    @Override
    public CargoBay clone() {
        CargoBay clone = (CargoBay) super.clone();
        clone.type = this.type;
        if (this.goods != null) clone.goods = new ArrayList<>(this.goods);
        clone.capacity = this.capacity;
        return clone;
    }

    /**
     * accept method for the visitor pattern for the PrintVisitor.
     *
     * @param printVisitor
     */
    @Override
    public void accept(PrintVisitor printVisitor) {
        printVisitor.visit(this);
    }
}
