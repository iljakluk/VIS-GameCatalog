package cz.vis.unitofwork;

import cz.vis.dao.*;
import cz.vis.dao.xml.*;
import java.nio.file.Path;

public class XMLUnitOfWork implements IUnitOfWork {
    private final XMLData data;

    public XMLUnitOfWork(Path path) {
        data = new XMLData(path);
    }

    @Override
    public IDeveloperDao createDeveloperDao() {
        return new DeveloperXMLDao(data);
    }

    @Override
    public IFavoriteDao createFavoriteDao() {
        return new FavoriteXMLDao(data);
    }

    @Override
    public IGameDao createGameDao() {
        return new GameXMLDao(data);
    }

    @Override
    public IGamePlatformDao createGamePlatformDao() {
        return new GamePlatformXMLDao(data);
    }

    @Override
    public IGenreDao createGenreDao() {
        return new GenreXMLDao(data);
    }

    @Override
    public IPlatformDao createPlatformDao() {
        return new PlatformXMLDao(data);
    }

    @Override
    public IPublisherDao createPublisherDao() {
        return new PublisherXMLDao(data);
    }

    @Override
    public IReviewDao createReviewDao() {
        return new ReviewXMLDao(data);
    }

    @Override
    public IUserDao createUserDao() {
        return new UserXMLDao(data);
    }

    @Override
    public void commit() {
        data.commit();
    }

    @Override
    public void rollback() {
        data.rollback();
    }

    @Override
    public void close() {
        data.close();
    }
}
