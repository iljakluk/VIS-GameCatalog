package cz.vis.unitofwork;

import cz.vis.dao.*;
import cz.vis.database.Database;
import cz.vis.identitymap.IdentityMap;

import java.sql.Connection;
import java.sql.SQLException;

public class SQLUnitOfWork implements IUnitOfWork {

    private final Connection connection;
    private final IdentityMap identityMap;

    public SQLUnitOfWork() {
        try {
            connection = Database.connect();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to open database connection.", e);
        }

        try {
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            try {
                connection.close();
            } catch (SQLException closeException) {
                e.addSuppressed(closeException);
            }
            throw new IllegalStateException("Unable to start transaction.", e);
        }

        identityMap = new IdentityMap();
    }

    @Override
    public IDeveloperDao createDeveloperDao() {
        return new DeveloperSQLDao(connection, identityMap);
    }

    @Override
    public IFavoriteDao createFavoriteDao() {
        return new FavoriteSQLDao(connection, identityMap);
    }

    @Override
    public IGameDao createGameDao() {
        return new GameSQLDao(connection, identityMap);
    }

    @Override
    public IGamePlatformDao createGamePlatformDao() {
        return new GamePlatformSQLDao(connection, identityMap);
    }

    @Override
    public IGenreDao createGenreDao() {
        return new GenreSQLDao(connection, identityMap);
    }

    @Override
    public IPlatformDao createPlatformDao() {
        return new PlatformSQLDao(connection, identityMap);
    }

    @Override
    public IPublisherDao createPublisherDao() {
        return new PublisherSQLDao(connection, identityMap);
    }

    @Override
    public IReviewDao createReviewDao() {
        return new ReviewSQLDao(connection, identityMap);
    }

    @Override
    public IUserDao createUserDao() {
        return new UserSQLDao(connection, identityMap);
    }

    @Override
    public void commit() {
        try {
            connection.commit();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to commit transaction.", e);
        }
    }

    @Override
    public void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to roll back transaction.", e);
        } finally {
            identityMap.clear();
        }
    }

    @Override
    public void close() {
        // Never commit unfinished work when closing the connection.
        try (Connection currentConnection = connection) {
            if (!currentConnection.isClosed()) {
                currentConnection.rollback();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to close unit of work.", e);
        } finally {
            identityMap.clear();
        }
    }
}
