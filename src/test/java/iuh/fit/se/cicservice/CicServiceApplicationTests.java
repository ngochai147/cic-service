package iuh.fit.se.cicservice;

import iuh.fit.se.cicservice.config.ThamSoChamDiem;
import iuh.fit.se.cicservice.service.chamdiem.BoTinhDiem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Clock;

import static org.assertj.core.api.Assertions.assertThat;

/** Kiểm chứng giai đoạn 1 — service khởi động sạch với cấu hình thật. */
@SpringBootTest
@ActiveProfiles("test")
class CicServiceApplicationTests {

    @Autowired
    private ThamSoChamDiem thamSoChamDiem;

    @Autowired
    private BoTinhDiem boTinhDiem;

    @Autowired
    private Clock clock;

    @Test
    @DisplayName("Context khởi động và nạp đủ bean cốt lõi")
    void contextLoads() {
        assertThat(thamSoChamDiem).isNotNull();
        assertThat(boTinhDiem).isNotNull();
        assertThat(clock).isNotNull();
        assertThat(thamSoChamDiem.getTrongSo().tong())
                .isCloseTo(1.0, org.assertj.core.data.Offset.offset(1e-9));
    }
}
