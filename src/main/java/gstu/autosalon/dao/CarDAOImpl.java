package gstu.autosalon.dao;

import gstu.autosalon.model.Car;
import gstu.autosalon.db.ConnectionManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarDAOImpl implements CarDAO {

    @Override
    public List<Car> getAllCars() {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM Cars";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                cars.add(extractCarFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cars;
    }

    @Override
    public Car getCarById(int id) {
        String sql = "SELECT * FROM Cars WHERE id = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractCarFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Car> getCarsByBrand(String brand) {
        List<Car> cars = new ArrayList<>();
        String sql = "SELECT * FROM Cars WHERE brand LIKE ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + brand + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    cars.add(extractCarFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cars;
    }

    @Override
    public boolean addCar(Car car) {
        String sql = "INSERT INTO Cars (brand, model, year, color, price, available) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setCarParameters(pstmt, car);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateCar(Car car) {
        String sql = "UPDATE Cars SET brand=?, model=?, year=?, color=?, price=?, available=? WHERE id=?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setCarParameters(pstmt, car);
            pstmt.setInt(7, car.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteCar(int id) {
        String sql = "DELETE FROM Cars WHERE id=?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Car extractCarFromResultSet(ResultSet rs) throws SQLException {
        return new Car(
                rs.getInt("id"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getInt("year"),
                rs.getString("color"),
                rs.getDouble("price"),
                rs.getBoolean("available")
        );
    }

    private void setCarParameters(PreparedStatement pstmt, Car car) throws SQLException {
        pstmt.setString(1, car.getBrand());
        pstmt.setString(2, car.getModel());
        pstmt.setInt(3, car.getYear());
        pstmt.setString(4, car.getColor());
        pstmt.setDouble(5, car.getPrice());
        pstmt.setBoolean(6, car.isAvailable());
    }
}