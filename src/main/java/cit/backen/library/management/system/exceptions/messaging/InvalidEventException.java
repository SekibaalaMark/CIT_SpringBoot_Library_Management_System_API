package cit.backen.library.management.system.exceptions.messaging;

public class InvalidEventException extends RuntimeException{
    public InvalidEventException(){
        super("Invalid Json Format");
    }
}
