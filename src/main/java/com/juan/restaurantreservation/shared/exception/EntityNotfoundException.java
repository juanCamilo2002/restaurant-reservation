package com.juan.restaurantreservation.shared.exception;

public class EntityNotfoundException extends RuntimeException{
    public EntityNotfoundException(String message) {
        super(message);
    }
}
