package cz.vis.dao;

import cz.vis.dao.model.UserDataModel;

public interface IUserDao {

    UserDataModel getUserById(int id);

    UserDataModel getUserByUsername(String username);
}
