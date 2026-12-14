package com.back.domain.member.member.service;

import com.back.domain.member.member.entity.Member;
import com.back.global.exception.ServiceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @Test
    @DisplayName("비밀번호는 암호화해서 저장하고, 맞는 비밀번호인지 확인할 수 있다")
    void t4() {
        Member member = memberService.join("user4", "1234", "유저4");

        assertThat(member.getPassword()).isNotEqualTo("1234");

        assertThatCode(() -> memberService.checkPassword(member, "1234"))
                .doesNotThrowAnyException();

        assertThatThrownBy(() -> memberService.checkPassword(member, "wrong-password"))
                .isInstanceOf(ServiceException.class)
                .hasMessage("401-2 : 비밀번호가 일치하지 않습니다.");
    }
}
