package com.example.autoloan;

import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.entity.LoanApplicationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureMockMvc(addFilters = false)
public class LoanApplicationTest {
    @Autowired
    LoanApplicationRepository repository;
    @Test
    public void repository_savesApplication_andFindsItByGeneratedId() {
        LoanApplication application = new LoanApplication("berik",new BigDecimal("1500000"),new BigDecimal("300000")
                ,"Berik",60,new BigDecimal("0.18"),new BigDecimal("50000"),new BigDecimal("300000"));
        LoanApplication saved = repository.save(application);
        Optional<LoanApplication> found = repository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getBorrowerName()).isEqualTo("berik");
    }
}
