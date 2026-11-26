
package interpreter.model.stmt;

import java.util.Optional;


import interpreter.model.PrgState;
import interpreter.exceptions.MyException;

public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;
    IStmt deepCopy();
}

