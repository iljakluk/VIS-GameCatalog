package cz.vis.service;

import cz.vis.dao.IUserDao;
import cz.vis.dao.model.UserDataModel;
import cz.vis.domain.model.User;
import cz.vis.domain.security.CurrentUser;
import cz.vis.service.mapper.UserMapper;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

public class AuthService implements IAuthService {

    private final IUnitOfWorkFactory unitOfWorkFactory;
    private final CurrentUser currentUser;

    public AuthService(IUnitOfWorkFactory unitOfWorkFactory, CurrentUser currentUser) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.currentUser = currentUser;
    }

    @Override
    public boolean login(String username, String password) {

        currentUser.logout();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }

        User loggedInUser;

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IUserDao userDao = unitOfWork.createUserDao();
            UserDataModel user = userDao.getUserByUsername(username);

            if (user == null || !user.isActive()) {
                return false;
            }

            if (!user.getPassword().equals(password)) {
                return false;
            }

            loggedInUser = UserMapper.toDomain(user);
        }

        currentUser.login(loggedInUser);
        return true;
    }

    @Override
    public void logout() {
        currentUser.logout();
    }
}
