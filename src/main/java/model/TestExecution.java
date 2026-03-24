package model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestExecution {

    private String executionId;
    private String testName;
    private long timestamp;
    private String status;
    private double durationMs;

     private String mongoPayloadId;
}
