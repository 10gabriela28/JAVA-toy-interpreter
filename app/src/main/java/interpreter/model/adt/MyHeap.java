
package interpreter.model.adt;

import java.util.Map;
import java.util.HashMap;

import interpreter.model.value.IValue;
import interpreter.exceptions.MyException;
import interpreter.exceptions.ADTException;

public class MyHeap implements IHeap {
    private Map<Integer, IValue> heap = new HashMap<>();
    private int nextFree = 1; // address 0 means null.

    @Override
    public synchronized int allocate(IValue value){
        int address = nextFree++;
        heap.put(address, value);
        return address;
    }

    @Override
    public synchronized IValue get(int address) throws ADTException {
        if (!isDefined(address)) {
            throw new ADTException("Address " + address + " is not defined in the heap!");
        }
        return heap.get(address);
    }

    @Override
    public synchronized void update(int address, IValue value) throws ADTException {
        if(!isDefined(address)){
            throw new ADTException("Address " + address + " has not been defined yet!");
        }
        heap.put(address, value);
    }

    @Override
    public synchronized boolean isDefined(int address){
        return heap.containsKey(address);
    }

    @Override
    public synchronized Map<Integer, IValue> getContent(){
        return new HashMap<>(heap);
    }

    @Override
    public synchronized void setContent(Map<Integer, IValue> content){
        heap = new HashMap<>(content);
    }

    @Override
    public synchronized String toString() {
        return heap.toString();
    }
}