package vn.rikkei.jobmatch.ai;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MatchRequest(
        @NotBlank @Size(min = 50, max = 6000) String cv,
        @Min(1) @Max(5) Integer limit) {
}
