package jnu.econovation.ecoknockbecentral.storage.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import io.swagger.v3.oas.annotations.media.Schema
import jnu.econovation.ecoknockbecentral.storage.exception.BadImageContentTypeException

@Schema(description = "이미지 업로드 URL 발급 요청")
data class CreateImageUploadUrlRequest(
    @field:Schema(
        description = "업로드할 이미지의 Content-Type. PUT 업로드 시 같은 Content-Type 헤더를 보내야 합니다.",
        allowableValues = ["image/png", "image/jpeg", "image/webp"],
        example = "image/png",
    )
    val contentType: String,
) {
    init {
        if (contentType !in EXTENSIONS) {
            throw BadImageContentTypeException()
        }
    }

    @get:JsonIgnore
    val extension: String
        get() = EXTENSIONS.getValue(contentType)

    companion object {
        private val EXTENSIONS = mapOf(
            "image/png" to "png",
            "image/jpeg" to "jpg",
            "image/webp" to "webp",
        )
    }
}
