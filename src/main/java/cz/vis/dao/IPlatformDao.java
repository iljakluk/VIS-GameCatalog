package cz.vis.dao;

import cz.vis.dao.model.PlatformDataModel;
import java.util.List;

public interface IPlatformDao {

    List<PlatformDataModel> getAllPlatforms();

    PlatformDataModel getPlatformById(int id);
}
