package gstu.autosalon.dao;

import gstu.autosalon.model.Car;
import java.util.List;

public interface CarDAO {
    List<Car> getAllCars();
    Car getCarById(int id);
    List<Car> getCarsByBrand(String brand);
    boolean addCar(Car car);
    boolean updateCar(Car car);
    boolean deleteCar(int id);
}