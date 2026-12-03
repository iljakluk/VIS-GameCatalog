package cz.vis.dao.xml;

import cz.vis.dao.IPlatformDao;
import cz.vis.dao.model.PlatformDataModel;
import java.util.*;

public class PlatformXMLDao implements IPlatformDao {
    private final XMLData data;

    public PlatformXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<PlatformDataModel> getAllPlatforms() {
        data.ensureOpen();
        return data.platforms.values().stream().sorted(Comparator.comparing(PlatformDataModel::getName)).toList();
    }

    @Override
    public PlatformDataModel getPlatformById(int id) {
        data.ensureOpen();
        return data.platforms.get(id);
    }
}
