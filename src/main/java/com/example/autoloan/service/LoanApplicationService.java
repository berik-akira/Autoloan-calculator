package com.example.autoloan.service;
import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.entity.LoanApplicationRepository;
import com.example.autoloan.domain.AnnuityCalculator;
import com.example.autoloan.domain.AutoLoan;
import com.example.autoloan.domain.PaymentSchedule;
import com.example.autoloan.domain.PaymentType;
import com.example.autoloan.dto.LoanApplicationRequest;
import com.example.autoloan.entity.LoanApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoanApplicationService {
    private final LoanApplicationRepository repository;
    private final AnnuityCalculator calculator;

    public LoanApplicationService(LoanApplicationRepository repository,AnnuityCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    public LoanApplication create(LoanApplicationRequest request) {
        AutoLoan loan = new AutoLoan(request.carModel(),request.carPrice(),request.downPayment()
        ,request.interestRate(),request.termMonths(),PaymentType.ANNUITY);
        PaymentSchedule schedule = calculator.calculate(loan);
        var monthlyPayment = schedule.firstPayment().totalAmount();

        LoanApplication application = new LoanApplication(request.borrowerName(),request.carPrice(),request.downPayment(),request.termMonths()
                ,request.interestRate(),monthlyPayment);
        return repository.save(application);
    }
    public LoanApplication findById(Long id) {
       return repository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка не найдена"));
    }

    public Page<LoanApplication> list(LoanApplicationStatus status, Pageable pageable){
        if(status == null) {return repository.findAll(pageable);}
        return repository.findByStatus(status,pageable);
    }
}
