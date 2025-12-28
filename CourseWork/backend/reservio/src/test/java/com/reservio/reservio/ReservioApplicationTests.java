package com.reservio.reservio;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import com.reservio.reservio.booking.repository.BookingRepository;
import com.reservio.reservio.offering.repository.OfferingRepository;
import com.reservio.reservio.users.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ReservioApplicationTests {

	@Test
	void contextLoads() {
	}

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void contextLoadsSuccessfully() {
		// Проверяем, что контекст загрузился и не null
		assertThat(applicationContext).isNotNull();

		// Опционально: проверяем, что основной класс приложения загружен
		assertThat(applicationContext.containsBeanDefinition("reservioApplication"))
				.isTrue();
	}

	@Test
	void databaseIsAccessible() {
		assertThat(applicationContext.getBean("dataSource")).isNotNull();

		// Или через JdbcTemplate
		JdbcTemplate jdbcTemplate = applicationContext.getBean(JdbcTemplate.class);
		Integer count = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
		assertThat(count).isEqualTo(1);
	}

	@Test
	void repositoriesAreRegistered() {
		assertThat(applicationContext.getBean(UserRepository.class)).isNotNull();
		assertThat(applicationContext.getBean(BookingRepository.class)).isNotNull();
		assertThat(applicationContext.getBean(OfferingRepository.class)).isNotNull();
	}
}
