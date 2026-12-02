package cz.vis.service;

import cz.vis.domain.model.Developer;
import cz.vis.domain.model.Genre;
import cz.vis.domain.model.Platform;
import cz.vis.domain.model.Publisher;

import java.util.List;

public interface ICatalogService {

    List<Developer> getAllDevelopers();

    List<Publisher> getAllPublishers();

    List<Genre> getAllGenres();

    List<Platform> getAllPlatforms();
}
