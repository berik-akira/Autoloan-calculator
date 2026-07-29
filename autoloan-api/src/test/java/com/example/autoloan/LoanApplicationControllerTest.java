package com.example.autoloan;

import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.entity.LoanApplicationStatus;
import com.example.autoloan.service.LoanApplicationService;
import com.example.autoloan.web.LoanApplicationController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@WebMvcTest(LoanApplicationController.class)
public class LoanApplicationControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockBean
    LoanApplicationService service;

    @Test
    @WithMockUser(roles = "ADMIN")
    public void list_returnsOk_withPagedApplications() throws Exception {
        LoanApplication application = new LoanApplication("Berik",new BigDecimal("15000000")
                ,new BigDecimal("3000000"),"Berik",60,new BigDecimal("0.18"),new BigDecimal("500000"),new BigDecimal("300000"));
        Page<LoanApplication> page = new PageImpl<>(List.of(application));
        when(service.list(any(),any())).thenReturn(page);

        mockMvc.perform(get("/api/loan-applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void list_withStatusFilter_passesStatusToService() throws Exception {
        LoanApplication application = new LoanApplication("Berik",new BigDecimal("15000000")
                ,new BigDecimal("3000000"),"Berik",60,new BigDecimal("0.18"),new BigDecimal("500000"),new BigDecimal("300000"));
        Page<LoanApplication> page = new PageImpl<>(List.of(application));
        when(service.list(any(),any())).thenReturn(page);

        mockMvc.perform(get("/api/loan-applications?status=NEW")).andExpect(status().isOk());
        verify(service).list(eq(LoanApplicationStatus.NEW),any());
    }
}
