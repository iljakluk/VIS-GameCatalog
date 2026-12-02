package cz.vis.service;

public interface IAuthService {

    boolean login(String username, String password);

    void logout();
}
