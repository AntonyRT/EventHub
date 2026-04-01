package au.edu.rmit.sept.webapp.services;
// Addded a lil exception here
public class RsvpAlreadyExistsException extends RuntimeException {
    public RsvpAlreadyExistsException(String message) {
        super(message);
    }
}

