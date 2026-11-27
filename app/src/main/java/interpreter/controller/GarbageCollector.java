
package interpreter.controller;

import java.util.*;
import java.util.stream.Collectors;
import interpreter.model.value.*;

import interpreter.model.PrgState;

public class GarbageCollector {
    private GarbageCollector() {}

    /** The addresses that occur in the RefValues of the SymTable. */
    public static Set<Integer> getAddrFromSymTable(Collection<IValue> symTableValues) {
        return symTableValues.stream()
                .filter(v -> v instanceof RefValue)
                .map(v -> ((RefValue) v).address())
                .collect(Collectors.toSet());
    }

    public static Set<Integer> reachableAddresses(Set<Integer> roots, Map<Integer, IValue> heap) {
        Set<Integer> reachable = new HashSet<>(roots);
        boolean change;
        do {
            change = false;
            Set<Integer> newAddresses = heap.entrySet().stream()
                    .filter(e -> reachable.contains(e.getKey()))
                    .map(Map.Entry::getValue)
                    .filter(v -> v instanceof RefValue)
                    .map(v -> ((RefValue) v).address())
                    .collect(Collectors.toSet());

            for (Integer addr : newAddresses) {
                if (!reachable.contains(addr)) {
                    reachable.add(addr);
                    change = true;
                }
            }
        } while (change);
        return reachable;
    }

    public static Map<Integer, IValue> safeGarbageCollector(Set<Integer> symTableAddr,
                                                            Map<Integer, IValue> heap) {
        Set<Integer> reachable = reachableAddresses(symTableAddr, heap);
        return heap.entrySet().stream()
                .filter(e -> reachable.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public static void safeGarbageCollector(List<PrgState> prgList) {
        if (prgList == null || prgList.isEmpty()) {
            return;
        }
        Set<Integer> allSymTableAddresses = prgList.stream()
                .flatMap(p -> getAddrFromSymTable(p.getSymTable().toMap().values()).stream())
                .collect(Collectors.toSet());

        var heap = prgList.get(0).getHeap();
        heap.setContent(safeGarbageCollector(allSymTableAddresses, heap.getContent()));
    }
}
