package com.jlmasa.pms_backend.identity;

import com.jlmasa.pms_backend.identity.service.AccountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import static org.assertj.core.api.Assertions.*;

class PasswordValidationTest {

    private final com.jlmasa.pms_backend.identity.repository.UserAccountRepository repo =
            Mockito.mock(com.jlmasa.pms_backend.identity.repository.UserAccountRepository.class);
    private final PasswordEncoder encoder = Mockito.mock(PasswordEncoder.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
    private final AccountService accountService = new AccountService(repo, encoder, clock);

    @ParameterizedTest
    @ValueSource(strings = { "short1", "password", "qwerty123", "" })
    void rejectsWeakOrTooShortPasswords(String badPassword) {
        Mockito.when(repo.existsByEmail(Mockito.anyString())).thenReturn(false);
        assertThatThrownBy(() -> accountService.createAccount("a@b.com", "A", badPassword))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void acceptsALongEnoughUncommonPassword() {
        Mockito.when(repo.existsByEmail(Mockito.anyString())).thenReturn(false);
        Mockito.when(encoder.encode(Mockito.anyString())).thenReturn("$2a$12$hashed");
        Mockito.when(repo.save(Mockito.any())).thenAnswer(inv -> inv.getArgument(0));
        assertThatCode(() -> accountService.createAccount("a@b.com", "A", "a-long-enough-passphrase"))
                .doesNotThrowAnyException();
    }

}
