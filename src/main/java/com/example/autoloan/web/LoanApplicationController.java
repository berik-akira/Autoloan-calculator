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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loan-applications")
public class LoanApplicationController {
    private final LoanApplicationService service;

    public LoanApplicationController(LoanApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public LoanApplication create(@Valid @RequestBody LoanApplicationRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public LoanApplication getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping
    public Page<LoanApplicationDto> list
            (@RequestParam (required = false)LoanApplicationStatus status,
                                          @PageableDefault(size = 20,sort = "createdAt",direction = Sort.Direction.DESC)
             Pageable pageable) {
        return service.list(status,pageable).map(LoanApplicationDto::from);
    }

}

