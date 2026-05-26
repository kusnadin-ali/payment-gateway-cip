package com.collage.payment_gateway.model;

import com.collage.payment_gateway.enums.ChannelType;
import com.collage.payment_gateway.enums.PaymentMethodType;
import com.collage.payment_gateway.enums.TransactionStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class TransactionTest {

    @Test
    void builder_createsTransactionWithAllFields() {
        Transaction transaction = Transaction.builder()
                .id("TX1")
                .orderId("INV-001")
                .channel(ChannelType.MOBILE_BANKING)
                .amount(new BigDecimal("150000"))
                .account("1234567890")
                .currency("IDR")
                .paymentMethod(PaymentMethodType.VIRTUAL_ACCOUNT)
                .status(TransactionStatus.PENDING)
                .corebankReference("CB123")
                .billerReference("BILLER456")
                .build();

        assertThat(transaction.getId()).isEqualTo("TX1");
        assertThat(transaction.getOrderId()).isEqualTo("INV-001");
        assertThat(transaction.getChannel()).isEqualTo(ChannelType.MOBILE_BANKING);
        assertThat(transaction.getAmount()).isEqualByComparingTo("150000");
        assertThat(transaction.getAccount()).isEqualTo("1234567890");
        assertThat(transaction.getCurrency()).isEqualTo("IDR");
        assertThat(transaction.getPaymentMethod()).isEqualTo(PaymentMethodType.VIRTUAL_ACCOUNT);
        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.PENDING);
        assertThat(transaction.getCorebankReference()).isEqualTo("CB123");
        assertThat(transaction.getBillerReference()).isEqualTo("BILLER456");
    }

    @Test
    void noArgsConstructor_defaultCurrencyIsIDR() {
        Transaction transaction = Transaction.builder()
                .id("TX2")
                .build();

        assertThat(transaction.getCurrency()).isEqualTo("IDR");
    }

    @Test
    void onCreate_setsCreatedAtAndUpdatedAt() {
        Transaction transaction = new Transaction();
        transaction.onCreate();

        assertThat(transaction.getCreatedAt()).isNotNull();
        assertThat(transaction.getUpdatedAt()).isNotNull();
    }

    @Test
    void onUpdate_updatesUpdatedAt() throws InterruptedException {
        Transaction transaction = new Transaction();
        transaction.onCreate();
        Thread.sleep(5);
        transaction.onUpdate();

        assertThat(transaction.getUpdatedAt()).isNotNull();
    }

    @Test
    void setterAndGetter_workCorrectly() {
        Transaction transaction = new Transaction();
        transaction.setId("TX3");
        transaction.setOrderId("INV-003");
        transaction.setStatus(TransactionStatus.SUCCESS);

        assertThat(transaction.getId()).isEqualTo("TX3");
        assertThat(transaction.getOrderId()).isEqualTo("INV-003");
        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.SUCCESS);
    }
}
