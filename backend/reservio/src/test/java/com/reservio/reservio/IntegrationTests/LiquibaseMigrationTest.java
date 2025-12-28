package com.reservio.reservio.IntegrationTests;

import com.reservio.reservio.users.entity.Role;
import com.reservio.reservio.users.entity.User;
import com.reservio.reservio.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.*;

@ActiveProfiles("test")
@Sql(scripts = "/db/test-data-h2.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@SpringBootTest
class RepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldLoadTestDataFromSqlScript() {
        User user = userRepository.findByEmail("admin@example.com").orElse(null);
        assertThat(user).isNotNull();
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
    }
}
