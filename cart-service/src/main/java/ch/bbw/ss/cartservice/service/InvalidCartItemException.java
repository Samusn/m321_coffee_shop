package ch.bbw.ss.cartservice.service;

/** Thrown when a cart item has an invalid product ID, quantity or unit price. */
public class InvalidCartItemException extends RuntimeException {

  public InvalidCartItemException(String message) {
    super(message);
  }
}
