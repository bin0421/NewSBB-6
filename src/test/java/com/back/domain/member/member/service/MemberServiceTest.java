package com.back.domain.member.member.service;

import com.back.domain.member.member.entity.Member;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
public class MemberServiceTest {
    @Autowired
    private MemberService memberService;

    @Test
    @DisplayName("회원마다 서로 다른 apiKey 가 발급된다")
    void t1() {
        List<String> apiKeys = Stream.of("system", "admin", "user1", "user2", "user3")
                .map(username -> memberService.findByUsername(username).get())
                .map(Member::getApiKey)
                .toList();

        assertThat(apiKeys).allSatisfy(apiKey -> assertThat(apiKey).isNotBlank());
        assertThat(apiKeys).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("새로 가입한 회원에게도 apiKey 가 발급된다")
    void t2() {
        Member member = memberService.join("user4", "1234", "유저4");

        assertThat(member.getApiKey()).isNotBlank();
    }

    @Test
    @DisplayName("개발·테스트 환경의 샘플 회원은 apiKey 가 username 과 같다")
    void t3() {
        Stream.of("system", "admin", "user1", "user2", "user3")
                .map(username -> memberService.findByUsername(username).get())
                .forEach(member -> assertThat(member.getApiKey()).isEqualTo(member.getUsername()));
    }
}
