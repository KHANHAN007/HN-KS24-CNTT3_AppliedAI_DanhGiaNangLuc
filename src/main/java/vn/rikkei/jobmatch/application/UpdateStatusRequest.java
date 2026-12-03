package vn.rikkei.jobmatch.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateStatusRequest(
        @NotBlank @Pattern(regexp = "SUBMITTED|REVIEWING|REJECTED|HIRED") String status) {
}
