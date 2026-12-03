package com.nordtafl.features.auth.application

import com.nordtafl.features.auth.domain.port.`in`.GoogleLoginCommand
import com.nordtafl.features.auth.domain.port.`in`.RequestOtpUseCase
import com.nordtafl.features.auth.domain.port.out.GoogleTokenValidatorPort
import com.nordtafl.features.auth.domain.port.out.GoogleUserInfo
import com.nordtafl.features.auth.domain.port.out.TokenGeneratorPort
import com.nordtafl.features.user.domain.model.User
import com.nordtafl.features.user.domain.model.value.Email
import com.nordtafl.features.user.domain.port.out.EmailValidationOutcome
import com.nordtafl.features.user.domain.port.out.EmailValidatorPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import com.nordtafl.shared.exception.ValidationException
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.UUID

@DisplayName("GoogleLoginService")
class GoogleLoginServiceTest {

    private lateinit var googleTokenValidator: GoogleTokenValidatorPort
    private lateinit var userRepository: UserRepositoryPort
    private lateinit var tokenGenerator: TokenGeneratorPort
    private lateinit var requestOtpUseCase: RequestOtpUseCase
    private lateinit var emailValidator: EmailValidatorPort
    private lateinit var service: GoogleLoginService

    @BeforeEach
    fun setUp() {
        googleTokenValidator = mockk()
        userRepository = mockk(relaxed = true)
        tokenGenerator = mockk(relaxed = true)
        requestOtpUseCase = mockk(relaxed = true)
        emailValidator = mockk()
        service = GoogleLoginService(
            googleTokenValidator,
            userRepository,
            tokenGenerator,
            requestOtpUseCase,
            emailValidator
        )
    }

    @Test
    fun `debe rechazar un correo temporal sin crear usuario ni enviar OTP`() {
        every { googleTokenValidator.validate("token") } returns
            GoogleUserInfo("temporal@mailinator.com", "Temporal", "google-1")
        every { emailValidator.validate("temporal@mailinator.com") } returns EmailValidationOutcome.Invalid
        every { userRepository.findByEmail(Email("temporal@mailinator.com")) } returns null

        assertThatThrownBy {
            service.loginWithGoogle(GoogleLoginCommand("token"))
        }.isInstanceOf(ValidationException::class.java)
            .hasMessage("El correo no es válido o es un dominio temporal no permitido")

        verify(exactly = 0) { userRepository.save(any()) }
        verify(exactly = 0) { requestOtpUseCase.request(any()) }
    }

    @Test
    fun `debe permitir el registro con Google si el correo no se pudo verificar`() {
        every { googleTokenValidator.validate("token") } returns
            GoogleUserInfo("nuevo@gmail.com", "Nuevo Usuario", "google-2")
        every { emailValidator.validate("nuevo@gmail.com") } returns EmailValidationOutcome.Unverifiable
        every { userRepository.findByEmail(Email("nuevo@gmail.com")) } returns null
        every { userRepository.save(any()) } answers {
            firstArg<User>().copy(id = UUID.randomUUID())
        }

        val result = service.loginWithGoogle(GoogleLoginCommand("token"))

        assertThat(result.isNewUser).isTrue()
        assertThat(result.requiereVerificacion).isTrue()
        assertThat(result.correoParaOtp).isEqualTo("nuevo@gmail.com")
        assertThat(result.accessToken).isNull()
        verify(exactly = 1) { userRepository.save(any()) }
        verify(exactly = 1) { requestOtpUseCase.request(any()) }
    }
}
