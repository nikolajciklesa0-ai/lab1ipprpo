package gstu.autosalon.exception;


public class PropertyFileNotFoundException extends Exception {
    public PropertyFileNotFoundException(String fileName) {
        super("Property file not found: " + fileName);
    }
}