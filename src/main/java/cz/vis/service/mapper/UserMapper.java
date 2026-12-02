package cz.vis.service.mapper;

import cz.vis.dao.model.UserDataModel;
import cz.vis.domain.model.Role;
import cz.vis.domain.model.User;

public class UserMapper {

    private UserMapper() {
    }

    public static User toDomain(UserDataModel dataModel) {
        return new User(
                dataModel.getId(),
                dataModel.getUsername(),
                Role.valueOf(dataModel.getRole()),
                dataModel.getEmail(),
                dataModel.getDisplayName(),
                dataModel.getBio(),
                dataModel.getCreatedAt(),
                dataModel.isActive()
        );
    }
}
