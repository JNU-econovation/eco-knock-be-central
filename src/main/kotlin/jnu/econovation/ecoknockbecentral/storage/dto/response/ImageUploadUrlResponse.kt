package jnu.econovation.ecoknockbecentral.storage.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

@Schema(description = "이미지 업로드 URL 발급 응답")
data class ImageUploadUrlResponse(
    @field:Schema(description = "이미지를 PUT으로 업로드할 Presigned URL")
    val uploadUrl: String,
    @field:Schema(description = "업로드 후 이미지에 접근할 수 있는 URL")
    val fileUrl: String,
    @field:Schema(description = "저장소 object key", example = "uploads/1/3f1c2a9e-7b1d-4c55-9a0e-2f6d8e1b4c7a.png")
    val key: String,
    @field:Schema(description = "uploadUrl 만료 시각", example = "2026-12-01T12:10:00Z")
    val expiresAt: Instant,
)
