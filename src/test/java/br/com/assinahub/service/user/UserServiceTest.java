package br.com.assinahub.service.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mapstruct.factory.Mappers;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.assinahub.TestFixtures;
import br.com.assinahub.dto.user.RegisterRequest;
import br.com.assinahub.dto.user.UserResponse;
import br.com.assinahub.exception.ConflictException;
import br.com.assinahub.exception.ResourceNotFoundException;
import br.com.assinahub.exception.UnauthorizedException;
import br.com.assinahub.mapper.user.UserMapper;
import br.com.assinahub.model.user.User;
import br.com.assinahub.repository.user.UserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder, userMapper);
    }

    @Nested
    @DisplayName("register")
    class Register {

        @Test
        @DisplayName("stores a password hash and the normalized email")
        void storesHashAndNormalizedEmail() {
            RegisterRequest request = TestFixtures.registerRequest(TestFixtures.NAME, "  Marina.Costa@Example.com ",
                    TestFixtures.PASSWORD);
            when(userRepository.existsByEmail(TestFixtures.EMAIL)).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            UserResponse response = userService.register(request);

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(captor.capture());
            User saved = captor.getValue();
            assertThat(saved.getEmail()).isEqualTo(TestFixtures.EMAIL);
            assertThat(saved.getPasswordHash()).isNotEqualTo(TestFixtures.PASSWORD);
            assertThat(passwordEncoder.matches(TestFixtures.PASSWORD, saved.getPasswordHash())).isTrue();
            assertThat(response.email()).isEqualTo(TestFixtures.EMAIL);
        }

        @Test
        @DisplayName("rejects an email that is already registered")
        void rejectsDuplicatedEmail() {
            when(userRepository.existsByEmail(TestFixtures.EMAIL)).thenReturn(true);

            assertThatThrownBy(() -> userService.register(TestFixtures.registerRequest()))
                    .isInstanceOf(ConflictException.class);

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("authenticate")
    class Authenticate {

        @Test
        @DisplayName("looks the user up by the normalized email")
        void looksUpNormalizedEmail() {
            User user = User.create(TestFixtures.NAME, TestFixtures.EMAIL,
                    passwordEncoder.encode(TestFixtures.PASSWORD));
            when(userRepository.findByEmail(TestFixtures.EMAIL)).thenReturn(Optional.of(user));

            User authenticated = userService.authenticate(" Marina.Costa@Example.com ", TestFixtures.PASSWORD);

            assertThat(authenticated).isSameAs(user);
        }

        @Test
        @DisplayName("rejects a wrong password")
        void rejectsWrongPassword() {
            User user = User.create(TestFixtures.NAME, TestFixtures.EMAIL,
                    passwordEncoder.encode(TestFixtures.PASSWORD));
            when(userRepository.findByEmail(TestFixtures.EMAIL)).thenReturn(Optional.of(user));

            assertThatThrownBy(() -> userService.authenticate(TestFixtures.EMAIL, TestFixtures.WRONG_PASSWORD))
                    .isInstanceOf(UnauthorizedException.class);
        }

        @Test
        @DisplayName("rejects an unknown email")
        void rejectsUnknownEmail() {
            when(userRepository.findByEmail(TestFixtures.EMAIL)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.authenticate(TestFixtures.EMAIL, TestFixtures.PASSWORD))
                    .isInstanceOf(UnauthorizedException.class);
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("fails when the user does not exist")
        void failsWhenUserDoesNotExist() {
            when(userRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.findById(1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
