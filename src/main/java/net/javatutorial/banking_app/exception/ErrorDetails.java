package net.javaguides.banking_app.exception;


import java.time.LocalDateTime;

public record ErrorDetails(LocalDateTime timestamp, String message,String detail,String errorCode){
}
