package cz.vis.dao;

import cz.vis.dao.model.PublisherDataModel;
import java.util.List;

public interface IPublisherDao {

    List<PublisherDataModel> getAllPublishers();

    PublisherDataModel getPublisherById(int id);
}
