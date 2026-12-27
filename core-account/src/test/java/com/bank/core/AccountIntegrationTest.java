package com.bank.core;

import com.bank.core.api.AccountResponse;
import com.bank.core.api.ErrorResponse;
import com.bank.core.api.OpenAccountRequest;
import com.bank.core.domain.AccountStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class AccountIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbcTemplate;

    private RestClient client() {
        return RestClient.create("http://localhost:" + port);
    }

    @Test
    void openAndGetAccount() {
        ResponseEntity<AccountResponse> created = client().post()
                .uri("/api/v1/accounts")
                .body(new OpenAccountRequest("정민규"))
                .retrieve()
                .toEntity(AccountResponse.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        AccountResponse body = created.getBody();
        assertThat(body).isNotNull();
        assertThat(body.accountNumber()).hasSize(12);
        assertThat(body.ownerName()).isEqualTo("정민규");
        assertThat(body.balance()).isZero();
        assertThat(body.status()).isEqualTo(AccountStatus.ACTIVE);

        AccountResponse fetched = client().get()
                .uri("/api/v1/accounts/{accountNumber}", body.accountNumber())
                .retrieve()
                .body(AccountResponse.class);

        assertThat(fetched).isNotNull();
        assertThat(fetched.accountNumber()).isEqualTo(body.accountNumber());
        assertThat(fetched.balance()).isZero();
    }

    @Test
    void getMissingAccountReturns404() {
        assertThatThrownBy(() -> client().get()
                .uri("/api/v1/accounts/{accountNumber}", "000000000000")
                .retrieve()
                .toEntity(ErrorResponse.class))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
    }

    @Test
    void negativeBalanceRejectedByDatabaseCheckConstraint() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO account (account_number, owner_name, balance, status) VALUES (?, ?, ?, ?)",
                "999999999999", "테스터", -1L, "ACTIVE"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
