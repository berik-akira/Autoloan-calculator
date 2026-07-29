package com.example.autoloan;

import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.service.LoanApplicationService;
import com.example.autoloan.web.LoanApplicationController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@WebMvcTest(LoanApplicationController.class)
public class LoanApplicationSecurityTest {
    @MockBean
    LoanApplicationService service;
    @Autowired
    MockMvc mockMvc;

    @Test
    public void getById_returnsUnauthorized_whenNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/loan-applications/99")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    public void getById_returnsForbidden_whenUserRequestsSomeoneElsesApplication() throws Exception {
        when(service.findById(any(),any())).thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));
        mockMvc.perform(get("/api/loan-applications/99")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void getById_returnsOk_whenRequestIsAuthorized() throws Exception {
        LoanApplication application = new LoanApplication("Berik",new BigDecimal("15000000")
                ,new BigDecimal("3000000"),"Berik",60,new BigDecimal("0.18"),new BigDecimal("500000"),new BigDecimal("300000"));
        when(service.findById(any(),any())).thenReturn(application);
        mockMvc.perform(get("/api/loan-applications/99")).andExpect(status().isOk());
    }

}
