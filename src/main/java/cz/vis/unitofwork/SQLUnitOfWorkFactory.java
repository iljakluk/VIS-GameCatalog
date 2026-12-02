package cz.vis.unitofwork;

public class SQLUnitOfWorkFactory implements IUnitOfWorkFactory {

    @Override
    public IUnitOfWork createUnitOfWork() {
        return new SQLUnitOfWork();
    }
}
