package model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestPayload {

    private String id;

    private String rawRequest;
    private String rawResponse;
    private String errorMessage;
    private String stackTrace;
}
