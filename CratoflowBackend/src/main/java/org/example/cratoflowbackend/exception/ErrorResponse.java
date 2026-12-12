package org.example.cratoflowbackend.exception;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class ErrorResponse {

    private Instant timestamp;
    private String message;
    private int status;

}
