
package interpreter.model.stmt;

import interpreter.model.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.model.exp.*;
import interpreter.exceptions.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ForkStmtTest {
    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());               // shared
        assertSame(parent.getOut(), child.getOut());                 // shared
        assertNotSame(parent.getSymTable(), child.getSymTable());    // a copy

        child.oneStep();                                             // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }
}