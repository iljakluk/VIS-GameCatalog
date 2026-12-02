package cz.vis.service;

import cz.vis.dao.IDeveloperDao;
import cz.vis.dao.IGenreDao;
import cz.vis.dao.IPlatformDao;
import cz.vis.dao.IPublisherDao;
import cz.vis.dao.model.DeveloperDataModel;
import cz.vis.dao.model.GenreDataModel;
import cz.vis.dao.model.PlatformDataModel;
import cz.vis.dao.model.PublisherDataModel;
import cz.vis.domain.model.Developer;
import cz.vis.domain.model.Genre;
import cz.vis.domain.model.Platform;
import cz.vis.domain.model.Publisher;
import cz.vis.service.mapper.DeveloperMapper;
import cz.vis.service.mapper.GenreMapper;
import cz.vis.service.mapper.PlatformMapper;
import cz.vis.service.mapper.PublisherMapper;
import cz.vis.domain.security.CurrentUser;
import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;

import java.util.ArrayList;
import java.util.List;

public class CatalogService implements ICatalogService {

    private final IUnitOfWorkFactory unitOfWorkFactory;
    private final CurrentUser currentUser;

    public CatalogService(IUnitOfWorkFactory unitOfWorkFactory, CurrentUser currentUser) {
        this.unitOfWorkFactory = unitOfWorkFactory;
        this.currentUser = currentUser;
    }

    @Override
    public List<Developer> getAllDevelopers() {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IDeveloperDao dao = unitOfWork.createDeveloperDao();

            List<DeveloperDataModel> data = dao.getAllDevelopers();
            List<Developer> items = new ArrayList<>();

            for (DeveloperDataModel item : data) {
                items.add(DeveloperMapper.toDomain(item));
            }

            return items;
        }
    }

    @Override
    public List<Publisher> getAllPublishers() {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IPublisherDao dao = unitOfWork.createPublisherDao();

            List<PublisherDataModel> data = dao.getAllPublishers();
            List<Publisher> items = new ArrayList<>();

            for (PublisherDataModel item : data) {
                items.add(PublisherMapper.toDomain(item));
            }

            return items;
        }
    }

    @Override
    public List<Genre> getAllGenres() {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IGenreDao dao = unitOfWork.createGenreDao();

            List<GenreDataModel> data = dao.getAllGenres();
            List<Genre> items = new ArrayList<>();

            for (GenreDataModel item : data) {
                items.add(GenreMapper.toDomain(item));
            }

            return items;
        }
    }

    @Override
    public List<Platform> getAllPlatforms() {

        currentUser.requireLoggedInUser();

        try (IUnitOfWork unitOfWork = unitOfWorkFactory.createUnitOfWork()) {

            IPlatformDao dao = unitOfWork.createPlatformDao();

            List<PlatformDataModel> data = dao.getAllPlatforms();
            List<Platform> items = new ArrayList<>();

            for (PlatformDataModel item : data) {
                items.add(PlatformMapper.toDomain(item));
            }

            return items;
        }
    }
}
