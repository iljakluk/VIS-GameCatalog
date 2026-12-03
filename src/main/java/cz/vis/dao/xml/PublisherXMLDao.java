package cz.vis.dao.xml;

import cz.vis.dao.IPublisherDao;
import cz.vis.dao.model.PublisherDataModel;
import java.util.*;

public class PublisherXMLDao implements IPublisherDao {
    private final XMLData data;

    public PublisherXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<PublisherDataModel> getAllPublishers() {
        data.ensureOpen();
        return data.publishers.values().stream().sorted(Comparator.comparing(PublisherDataModel::getName)).toList();
    }

    @Override
    public PublisherDataModel getPublisherById(int id) {
        data.ensureOpen();
        return data.publishers.get(id);
    }
}
