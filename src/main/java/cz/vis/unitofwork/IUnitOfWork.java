package cz.vis.unitofwork;

import cz.vis.dao.*;

public interface IUnitOfWork extends AutoCloseable {

    IDeveloperDao createDeveloperDao();

    IFavoriteDao createFavoriteDao();

    IGameDao createGameDao();

    IGamePlatformDao createGamePlatformDao();

    IGenreDao createGenreDao();

    IPlatformDao createPlatformDao();

    IPublisherDao createPublisherDao();

    IReviewDao createReviewDao();

    IUserDao createUserDao();

    void commit();

    void rollback();

    @Override
    void close();
}
