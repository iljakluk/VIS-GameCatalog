package cz.vis.unitofwork;

import cz.vis.configuration.Config;
import java.io.IOException;
import java.nio.file.*;

public class XMLUnitOfWorkFactory implements IUnitOfWorkFactory {
    private final Path path;

    public XMLUnitOfWorkFactory() {
        this(Path.of(Config.get("xml.path")));
    }

    public XMLUnitOfWorkFactory(Path path) {
        this.path = path.toAbsolutePath();
        try {
            Files.createDirectories(this.path.getParent());
            if (Files.notExists(this.path)) {
                Files.copy(Path.of("config/game_catalog_seed.xml"), this.path);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize XML catalog.", e);
        }
    }

    @Override
    public IUnitOfWork createUnitOfWork() {
        return new XMLUnitOfWork(path);
    }
}
