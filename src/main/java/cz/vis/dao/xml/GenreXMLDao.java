package cz.vis.dao.xml;

import cz.vis.dao.IGenreDao;
import cz.vis.dao.model.GenreDataModel;
import java.util.*;

public class GenreXMLDao implements IGenreDao {
    private final XMLData data;

    public GenreXMLDao(XMLData data) {
        this.data = data;
    }

    @Override
    public List<GenreDataModel> getAllGenres() {
        data.ensureOpen();
        return data.genres.values().stream().sorted(Comparator.comparing(GenreDataModel::getName)).toList();
    }

    @Override
    public GenreDataModel getGenreById(int id) {
        data.ensureOpen();
        return data.genres.get(id);
    }
}
