package com.collage.payment_gateway;

import com.collage.payment_gateway.client.BillerAggregatorClient;
import com.collage.payment_gateway.client.CoreBankClient;
import com.collage.payment_gateway.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class PaymentGatewayApplicationTests {

	@MockitoBean
	TransactionRepository transactionRepository;

	@MockitoBean
	JdbcTemplate jdbcTemplate;

	@MockitoBean
	CoreBankClient coreBankClient;

	@MockitoBean
	BillerAggregatorClient billerAggregatorClient;

	@Test
	void contextLoads() {
	}

}
