package com.scheduling.shared.security;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.scheduling.modules.profile.controller.ProfileController;
import com.scheduling.modules.profile.service.DetailProfileService;
import com.scheduling.modules.profile.service.UpdateAvatarService;
import com.scheduling.modules.profile.service.UpdateProfileService;
import com.scheduling.shared.exception.GlobalExceptionHandler;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = ProfileController.class)
@Import({SecurityConfig.class, AuthFilter.class, GlobalExceptionHandler.class})
class SecurityConfigTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private JwtService jwtService;
  @MockBean private CustomUserDetailsService customUserDetailsService;
  @MockBean private DetailProfileService detailProfileService;
  @MockBean private UpdateProfileService updateProfileService;
  @MockBean private UpdateAvatarService updateAvatarService;

  @Test
  @DisplayName("Deve responder 401 quando a requisição não traz token")
  void shouldReturn401WhenNoToken() throws Exception {
    mockMvc.perform(get("/api/v1/profile/me")).andExpect(status().isUnauthorized());
  }

  @Test
  @DisplayName("Deve responder 401 quando o token está expirado, para o front tentar o refresh")
  void shouldReturn401WhenTokenIsExpired() throws Exception {
    when(jwtService.extractUsername(anyString()))
        .thenThrow(new ExpiredJwtException(null, null, "expirado"));

    mockMvc
        .perform(get("/api/v1/profile/me").header("Authorization", "Bearer token-expirado"))
        .andExpect(status().isUnauthorized());
  }
}
