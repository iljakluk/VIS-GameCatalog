package cz.vis.dao;

import cz.vis.dao.model.GenreDataModel;
import java.util.List;

public interface IGenreDao {

    List<GenreDataModel> getAllGenres();

    GenreDataModel getGenreById(int id);
}
