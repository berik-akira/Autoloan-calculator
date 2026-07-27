package com.example.autoloan.web;

import com.example.autoloan.dto.LoanApplicationDto;
import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.dto.LoanApplicationRequest;
import com.example.autoloan.entity.LoanApplicationStatus;
import com.example.autoloan.service.LoanApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loan-applications")
public class LoanApplicationController {
    private final LoanApplicationService service;

    public LoanApplicationController(LoanApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public LoanApplication create(@Valid @RequestBody LoanApplicationRequest request, Principal principal) {
        return service.create(request, principal.getName());
    }

    @GetMapping("/{id}")
    public LoanApplication getById(@PathVariable Long id, Authentication authentication) {
        return service.findById(id,authentication);
    }

    @GetMapping
    public Page<LoanApplicationDto> list
            (@RequestParam (required = false)LoanApplicationStatus status,
                                          @PageableDefault(size = 20,sort = "createdAt",direction = Sort.Direction.DESC)
             Pageable pageable) {
        return service.list(status,pageable).map(LoanApplicationDto::from);
    }

}

