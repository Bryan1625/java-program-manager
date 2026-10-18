package io.github.bryan1625.common.error;

import java.time.Instant;
import java.util.List;
public record ApiError(Instant timestamp, int status, String error, String mensaje, List<String> detalles){
        public static ApiError of(int status, String error, String mensaje, List<String> detalles){
            return new ApiError(Instant.now(), status, error, mensaje, detalles);
        }
}

