package ru.ifmo.se.api.infrastructure.webrtc

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Service
import ru.ifmo.se.api.application.interview.IceServerConfig
import ru.ifmo.se.api.application.interview.LiveCodingSessionCredentials
import ru.ifmo.se.api.application.interview.LiveCodingSessionProvider
import ru.ifmo.se.api.domain.common.uuidV7
import ru.ifmo.se.api.domain.interview.InterviewId
import java.time.Instant

@Service
@ConfigurationProperties(prefix = "app.live-coding")
class WsAndWebRtcLiveCodingSessionProvider : LiveCodingSessionProvider {
    lateinit var wsUrlTemplate: String
    lateinit var iceServers: List<IceServerProperties>

    override fun createSession(
        interviewId: InterviewId,
        expiresAt: Instant,
    ): LiveCodingSessionCredentials {
        val token = uuidV7().toString()
        val websocketUrl = wsUrlTemplate.format(interviewId.value)
        val serverConfigs =
            iceServers.map {
                IceServerConfig(
                    urls = it.urls,
                    username = it.username,
                    credential = it.credential,
                )
            }

        return LiveCodingSessionCredentials(
            interviewId = interviewId,
            websocketUrl = websocketUrl,
            token = token,
            expiresAt = expiresAt,
            iceServers = serverConfigs,
        )
    }

    class IceServerProperties {
        lateinit var urls: List<String>
        var username: String? = null
        var credential: String? = null
    }
}
