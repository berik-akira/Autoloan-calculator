CREATE TABLE loan_application (
                                  id BIGSERIAL PRIMARY KEY,
                                  borrower_name VARCHAR(255) NOT NULL,
                                  car_price NUMERIC(15, 2) NOT NULL,
                                  down_payment NUMERIC(15, 2) NOT NULL,
                                  term_months INT NOT NULL,
                                  interest_rate NUMERIC(5, 4) NOT NULL,
                                  monthly_payment NUMERIC(15, 2) NOT NULL,
                                  status VARCHAR(20) NOT NULL,
                                  created_at TIMESTAMP NOT NULL,
                                  scored_at TIMESTAMP
);