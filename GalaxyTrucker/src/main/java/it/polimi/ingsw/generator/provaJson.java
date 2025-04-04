package it.polimi.ingsw.generator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class provaJson {
    public  static void main (String[] args) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        try(
                FileReader reader = new FileReader("/Users/alessandro/Desktop/prova.json");
                BufferedReader bufferedReader = new BufferedReader(reader);
        ) {
                ArrayList<Car> cars= mapper.readValue(bufferedReader, new TypeReference<ArrayList<Car>>(){});
                System.out.println(cars.get(0).getName()+"\n"+cars.get(0).getColor()+"\n"+cars.get(1).getName()+"\n"+cars.get(1).getColor()+"\n");
                cars.get(0).getMan().stamp();
                cars.get(1).getMan().stamp();
            }
        }

       // mapper.writeValue(new File("/Users/alessandro/Desktop/car.json"), car);
        //byte[] bytes = mapper.writeValueAsBytes(car);
        //System.out.println(bytes);
        //String string = mapper.writeValueAsString(car);
        //System.out.println(string);
    }


class Car {
    private String name;
    private String color;
    private Man man;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
    public Man getMan() {
        return man;
    }
    public void setMan(Man man) {
        this.man = man;
    }
}
    class Man{
        private String name;
        private String surn;

        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }
        public String getSurn() {
            return surn;
        }
        public void setSurn(String surn) {
            this.surn = surn;
        }
        public void stamp() {
            System.out.println(name + " " + surn);
        }
    }

