package jnu.econovation.ecoknockbecentral.storage.dto.request

import jnu.econovation.ecoknockbecentral.storage.exception.BadImageContentTypeException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class CreateImageUploadUrlRequestTest {

    @Test
    fun `허용된 이미지 Content-Type은 확장자로 변환된다`() {
        assertThat(CreateImageUploadUrlRequest("image/png").extension).isEqualTo("png")
        assertThat(CreateImageUploadUrlRequest("image/jpeg").extension).isEqualTo("jpg")
        assertThat(CreateImageUploadUrlRequest("image/webp").extension).isEqualTo("webp")
    }

    @Test
    fun `허용되지 않은 Content-Type이면 예외가 발생한다`() {
        assertThatThrownBy { CreateImageUploadUrlRequest("image/gif") }
            .isInstanceOf(BadImageContentTypeException::class.java)
        assertThatThrownBy { CreateImageUploadUrlRequest("application/pdf") }
            .isInstanceOf(BadImageContentTypeException::class.java)
    }
}
