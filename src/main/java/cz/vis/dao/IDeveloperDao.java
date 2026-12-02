package cz.vis.dao;

import cz.vis.dao.model.DeveloperDataModel;
import java.util.List;

public interface IDeveloperDao {

    List<DeveloperDataModel> getAllDevelopers();

    DeveloperDataModel getDeveloperById(int id);
}
