package gstu.autosalon.dao;

import gstu.autosalon.model.Client;
import java.util.List;

public interface ClientDAO {
    List<Client> getAllClients();
    Client getClientById(int id);
    List<Client> getClientsByBudgetRange(double minBudget, double maxBudget);
    boolean addClient(Client client);
    boolean updateClient(Client client);
    boolean deleteClient(int id);
}