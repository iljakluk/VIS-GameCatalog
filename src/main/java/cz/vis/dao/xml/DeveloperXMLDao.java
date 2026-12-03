package cz.vis.dao.xml;

import cz.vis.dao.IDeveloperDao;
import cz.vis.dao.model.DeveloperDataModel;
import java.util.*;

public class DeveloperXMLDao implements IDeveloperDao {
    private final XMLData data;

    public DeveloperXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<DeveloperDataModel> getAllDevelopers() {
        data.ensureOpen();
        return data.developers.values().stream().sorted(Comparator.comparing(DeveloperDataModel::getName)).toList();
    }

    @Override
    public DeveloperDataModel getDeveloperById(int id) {
        data.ensureOpen();
        return data.developers.get(id);
    }
}
