package jnu.econovation.ecoknockbecentral.storage.service

import jnu.econovation.ecoknockbecentral.member.dto.MemberInfoDTO
import jnu.econovation.ecoknockbecentral.member.model.vo.ActiveStatus
import jnu.econovation.ecoknockbecentral.member.model.vo.Cohort
import jnu.econovation.ecoknockbecentral.member.model.vo.Role
import jnu.econovation.ecoknockbecentral.storage.config.CloudStorageClientConfiguration
import jnu.econovation.ecoknockbecentral.storage.config.CloudStorageConfig
import jnu.econovation.ecoknockbecentral.storage.dto.request.CreateImageUploadUrlRequest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import java.net.URI
import java.time.Duration
import java.time.Instant

class CloudStorageServiceTest {
    private val config = CloudStorageConfig(
        host = "http://localhost",
        port = "8333",
        publicUrl = "https://files.example.com",
        bucket = "eco-knock",
        region = "us-east-1",
        accessKey = "test-access-key",
        secretKey = "test-secret-key",
        uploadUrlExpiration = Duration.ofMinutes(10),
    )
    private val presigner = CloudStorageClientConfiguration(config).s3Presigner()
    private val service = CloudStorageService(config, presigner)
    private val memberInfo = MemberInfoDTO(
        1L,
        100L,
        Role.USER,
        Cohort(1),
        "테스트 회원",
        ActiveStatus.OB,
    )

    @AfterEach
    fun tearDown() {
        presigner.close()
    }

    @Test
    fun `회원별 경로에 Content-Type이 서명된 PUT 업로드 URL을 발급한다`() {
        val before = Instant.now()

        val response = service.createImageUploadUrl(memberInfo, CreateImageUploadUrlRequest("image/png"))

        assertThat(response.key).matches("uploads/1/[0-9a-f-]{36}[.]png")
        assertThat(response.fileUrl).isEqualTo("https://files.example.com/buckets/eco-knock/${response.key}")

        val uploadUrl = URI(response.uploadUrl)
        assertThat("${uploadUrl.scheme}://${uploadUrl.authority}").isEqualTo("http://localhost:8333")
        assertThat(uploadUrl.path).isEqualTo("/eco-knock/${response.key}")
        assertThat(uploadUrl.query)
            .contains("X-Amz-Expires=600")
            .contains("X-Amz-SignedHeaders=content-type")

        assertThat(response.expiresAt)
            .isAfterOrEqualTo(before.plus(Duration.ofMinutes(10)).minusSeconds(1))
            .isBeforeOrEqualTo(Instant.now().plus(Duration.ofMinutes(10)))
    }

    @Test
    fun `요청마다 다른 object key를 발급한다`() {
        val request = CreateImageUploadUrlRequest("image/webp")

        val first = service.createImageUploadUrl(memberInfo, request)
        val second = service.createImageUploadUrl(memberInfo, request)

        assertThat(first.key).isNotEqualTo(second.key)
    }
}
