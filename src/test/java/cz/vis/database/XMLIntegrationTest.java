package cz.vis.database;

import cz.vis.unitofwork.IUnitOfWork;
import cz.vis.unitofwork.IUnitOfWorkFactory;
import cz.vis.unitofwork.XMLUnitOfWorkFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class XMLIntegrationTest {

    static void main() throws IOException {
        Path directory = Files.createTempDirectory("game-catalog-xml-test-");
        Path path = directory.resolve("catalog.xml");
        try {
            IUnitOfWorkFactory factory = new XMLUnitOfWorkFactory(path);
            DaoTest.run(factory);
            UnitOfWorkTest.run(factory);
            ServiceTest.run(factory);
            AuthTest.run(factory);
            UseCaseTest.run(factory);
            AdditionalUseCaseTest.run(factory);

            // Closing without commit must leave the saved file unchanged.
            try (IUnitOfWork unitOfWork = factory.createUnitOfWork()) {
                int id = unitOfWork.createGameDao().getAllGames().getFirst().getId();
                unitOfWork.createGameDao().deleteGame(id);
            }
            // New factory reads the persisted XML independently.
            try (IUnitOfWork unitOfWork = new XMLUnitOfWorkFactory(path).createUnitOfWork()) {
                if (unitOfWork.createGameDao().getAllGames().size() != 3) {
                    throw new IllegalStateException("Uncommitted changes were saved.");
                }
            }
            System.out.println("XML close without commit: true");
            System.out.println("All XML integration tests passed.");
        } finally {
            Files.deleteIfExists(path);
            Files.deleteIfExists(directory);
        }
    }
}
