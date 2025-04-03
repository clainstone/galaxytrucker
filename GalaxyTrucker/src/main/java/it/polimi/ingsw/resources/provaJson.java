package it.polimi.ingsw.resources;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;

public class provaJson {
    public  static void main (String[] args) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        //mapper.configure(SerializationFeature., false);
        Car car = new Car("Ferrari", "red" );
        mapper.writeValue(new File("/Users/alessandro/Desktop/car.json"), car);
        byte[] bytes = mapper.writeValueAsBytes(car);
        System.out.println(bytes);
        String string = mapper.writeValueAsString(car);
        System.out.println(string);
    }
}

class Car{
    private String name;
    private String color;
    public Car(String name, String color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }
}
