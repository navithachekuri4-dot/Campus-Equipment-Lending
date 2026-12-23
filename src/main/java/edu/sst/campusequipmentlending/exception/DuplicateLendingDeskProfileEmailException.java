package edu.sst.campusequipmentlending.exception;

public class DuplicateLendingDeskProfileEmailException extends RuntimeException {
    public DuplicateLendingDeskProfileEmailException() {
        super("Contact email already registered");
    }
}
