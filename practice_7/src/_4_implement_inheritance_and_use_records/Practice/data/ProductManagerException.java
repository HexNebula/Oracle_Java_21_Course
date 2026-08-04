package _4_implement_inheritance_and_use_records.Practice.data;

/**
 * @author an2s
 **/
public class ProductManagerException extends Exception {
    public ProductManagerException() {
    }

    public ProductManagerException(String message) {
        super(message);
    }

    public ProductManagerException(String message, Throwable cause) {
        super(message, cause);
    }
}
