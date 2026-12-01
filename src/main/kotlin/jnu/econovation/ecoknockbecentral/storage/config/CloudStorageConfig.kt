package jnu.econovation.ecoknockbecentral.storage.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "cloud-storage")
data class CloudStorageConfig(
    val host: String,
    val port: String,
    val publicUrl: String,
    val bucket: String,
    val region: String,
    val accessKey: String,
    val secretKey: String,
    val uploadUrlExpiration: Duration,
)
