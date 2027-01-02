package com.eolpeek.global.health;

import com.eolpeek.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

  @GetMapping("/api/v1/health")
  public ApiResponse<HealthResponse> health() {
    return ApiResponse.ok("서버가 정상적으로 동작 중입니다.", new HealthResponse("UP"));
  }

  public record HealthResponse(String status) {}
}
