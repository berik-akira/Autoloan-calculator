package com.example.autoloan.service;
import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.entity.LoanApplicationRepository;
import com.example.autoloan.domain.AnnuityCalculator;
import com.example.autoloan.domain.AutoLoan;
import com.example.autoloan.domain.PaymentSchedule;
import com.example.autoloan.domain.PaymentType;
import com.example.autoloan.dto.LoanApplicationRequest;
import com.example.autoloan.entity.LoanApplicationStatus;
import com.example.autoloan.event.LoanApplicationCreatedEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoanApplicationService {
    private static final String LOAN_APPLICATIONS_TOPIC = "loan-applications";
    private final LoanApplicationRepository repository;
    private final AnnuityCalculator calculator;
    private final KafkaTemplate<String, LoanApplicationCreatedEvent> kafkaTemplate;

    public LoanApplicationService(LoanApplicationRepository repository, AnnuityCalculator calculator, KafkaTemplate<String
            , LoanApplicationCreatedEvent> kafkaTemplate) {
        this.repository = repository;
        this.calculator = calculator;
        this.kafkaTemplate = kafkaTemplate;
    }

    public LoanApplication create(LoanApplicationRequest request,String ownerUserName) {
        AutoLoan loan = new AutoLoan(request.carModel(),request.carPrice(),request.downPayment()
        ,request.interestRate(),request.termMonths(),PaymentType.ANNUITY);
        PaymentSchedule schedule = calculator.calculate(loan);
        var monthlyPayment = schedule.firstPayment().totalAmount();

        LoanApplication application = new LoanApplication(request.borrowerName(),
                request.carPrice(),
                request.downPayment()
                ,ownerUserName,
                request.termMonths(),
                request.interestRate(),
                monthlyPayment,
                request.monthlyIncome());
        LoanApplication saved = repository.save(application);
        LoanApplicationCreatedEvent event = new LoanApplicationCreatedEvent(saved.getId(), saved.getMonthlyPayment(),saved.getMonthlyIncome());
        kafkaTemplate.send(LOAN_APPLICATIONS_TOPIC,event);
        return saved;
    }
    public LoanApplication findById(Long id, Authentication authentication) {
       var found = repository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка не найдена"));
       boolean isAdmin = false;
       for (GrantedAuthority authority: authentication.getAuthorities()) {
           if(authority.getAuthority().equals("ROLE_ADMIN")) {
               isAdmin = true;
           }
       }
       if(isAdmin) {return found;}
       if(!isAdmin && authentication.getName().equals(found.getOwnerUserName())) {return found;}
       else throw new ResponseStatusException(HttpStatus.FORBIDDEN,"У Вас нет прав смотреть на чужие заявки");
    }

    public Page<LoanApplication> list(LoanApplicationStatus status, Pageable pageable){
        if(status == null) {return repository.findAll(pageable);}
        return repository.findByStatus(status,pageable);
    }
}
