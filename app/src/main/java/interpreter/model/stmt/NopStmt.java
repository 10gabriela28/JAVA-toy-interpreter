
package interpreter.model.stmt;

import java.util.Optional;

import interpreter.model.PrgState;
import interpreter.exceptions.MyException;

public class NopStmt implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        return Optional.empty();
    }

    @Override
    public IStmt deepCopy() {
        return new NopStmt();
    }

    @Override
    public String toString() {
        return "nop";
    }
}
