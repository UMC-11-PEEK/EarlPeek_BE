package com.eolpeek.global.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eolpeek.global.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTests {

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new TestController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void success() throws Exception {
    mockMvc
        .perform(get("/test"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.isSuccess").value(true))
        .andExpect(jsonPath("$.code").value("COMMON200"))
        .andExpect(jsonPath("$.result").value("ok"));
  }

  @Test
  void invalidRequest() throws Exception {
    mockMvc
        .perform(post("/test").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.isSuccess").value(false))
        .andExpect(jsonPath("$.code").value("COMMON4001"))
        .andExpect(jsonPath("$.message").value("이름을 입력해주세요."));
  }

  @Test
  void businessError() throws Exception {
    mockMvc
        .perform(get("/test/business"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.isSuccess").value(false))
        .andExpect(jsonPath("$.code").value("COMMON4091"));
  }

  @Test
  void integrityError() throws Exception {
    mockMvc
        .perform(get("/test/integrity"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("COMMON4091"));
  }

  @Test
  void responseStatusError() throws Exception {
    mockMvc
        .perform(get("/test/missing"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("COMMON404"));
  }

  @Test
  void unexpectedError() throws Exception {
    mockMvc
        .perform(get("/test/unexpected"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.code").value("COMMON500"))
        .andExpect(jsonPath("$.message").value("서버 내부 오류가 발생했습니다."));
  }

  @RestController
  static class TestController {

    @GetMapping("/test")
    ApiResponse<String> success() {
      return ApiResponse.ok("조회 성공", "ok");
    }

    @PostMapping("/test")
    ApiResponse<Void> create(@Valid @RequestBody TestRequest request) {
      return ApiResponse.ok("요청 성공", null);
    }

    @GetMapping("/test/business")
    void business() {
      throw new BusinessException(CommonErrorCode.DATA_INTEGRITY_VIOLATION);
    }

    @GetMapping("/test/integrity")
    void integrity() {
      throw new DataIntegrityViolationException("DB detail");
    }

    @GetMapping("/test/missing")
    void missing() {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "데이터가 없습니다.");
    }

    @GetMapping("/test/unexpected")
    void unexpected() {
      throw new IllegalStateException("내부 정보");
    }
  }

  record TestRequest(@NotBlank(message = "이름을 입력해주세요.") String name) {}
}
