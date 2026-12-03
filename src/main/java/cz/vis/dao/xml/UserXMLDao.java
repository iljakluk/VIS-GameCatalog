package cz.vis.dao.xml;

import cz.vis.dao.IUserDao;
import cz.vis.dao.model.UserDataModel;

public class UserXMLDao implements IUserDao {
    private final XMLData data;

    public UserXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public UserDataModel getUserById(int id) {
        data.ensureOpen();
        return data.users.get(id);
    }

    @Override
    public UserDataModel getUserByUsername(String username) {
        data.ensureOpen();
        return data.users.values().stream().filter(user -> user.getUsername().equals(username)).findFirst().orElse(null);
    }
}
