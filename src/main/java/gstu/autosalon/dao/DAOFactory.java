package gstu.autosalon.dao;

public class DAOFactory {
    private static final CarDAO carDAO = new CarDAOImpl();
    private static final ClientDAO clientDAO = new ClientDAOImpl();

    public static CarDAO getCarDAO() {
        return carDAO;
    }

    public static ClientDAO getClientDAO() {
        return clientDAO;
    }
}