package night.milkyway.antisocialcord.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.EncodeDefault.Mode
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import night.milkyway.antisocialcord.internal.utils.EnumIntSerializer

@Serializable
data class RpcPayload(
    @SerialName("cmd")
    val command: RpcCommand,
    @EncodeDefault(Mode.NEVER)
    val nonce: String? = null,
    @SerialName("evt")
    @EncodeDefault(Mode.NEVER)
    val event: RpcEvent? = null,
    @EncodeDefault(Mode.NEVER)
    val args: ActivityArguments? = null,
    @EncodeDefault(Mode.NEVER)
    val data: RpcError? = null
)

@Serializable
enum class RpcEvent {
    READY,
    ERROR
}

@Serializable
data class RpcError(
    val code: Int? = null,
    val message: String? = null
)

@Serializable
data class ActivityArguments(
    val pid: Int = 1,
    val activity: Activity? = null
)

@Serializable
data class Activity(
    @SerialName("application_id")
    @EncodeDefault(Mode.NEVER)
    val applicationId: Long? = null,
    val name: String,
    @EncodeDefault(Mode.NEVER)
    val state: String? = null,
    @EncodeDefault(Mode.NEVER)
    @SerialName("state_url")
    val stateUrl: String? = null,
    @EncodeDefault(Mode.NEVER)
    val details: String? = null,
    @EncodeDefault(Mode.NEVER)
    @SerialName("session_id")
    val sessionId: String? = null,
    @EncodeDefault(Mode.NEVER)
    @SerialName("details_url")
    val detailsUrl: String? = null,
    @SerialName("type")
    val activityType: ActivityType,
    @EncodeDefault(Mode.NEVER)
    @SerialName("status_display_type")
    val statusDisplayType: StatusDisplayType? = null,
    @EncodeDefault(Mode.NEVER)
    val timestamps: ActivityTimestamps? = null,
    @EncodeDefault(Mode.NEVER)
    val assets: ActivityAssets? = null,
    @EncodeDefault(Mode.NEVER)
    val party: ActivityParty? = null,
    @EncodeDefault(Mode.NEVER)
    val secrets: ActivitySecrets? = null,
    @EncodeDefault(Mode.NEVER)
    @SerialName("parent_application_id")
    val parentApplicationId: Long? = null,
    @EncodeDefault(Mode.NEVER)
    @SerialName("supported_platforms")
    val supportedPlatforms: List<ActivityGamePlatforms>? = null,
    @EncodeDefault(Mode.NEVER)
    val buttons: List<ActivityButton>? = null
)

internal class StatusDisplayTypeSerializer : EnumIntSerializer<StatusDisplayType>(StatusDisplayType.entries)

@Serializable(with = StatusDisplayTypeSerializer::class)
enum class StatusDisplayType(val value: Int) {
    NAME(0),
    STATE(1),
    DETAILS(2)
}

@Serializable
data class ActivityAssets(
    @SerialName("large_image")
    @EncodeDefault(Mode.NEVER)
    val largeImage: String? = null,
    @SerialName("large_text")
    @EncodeDefault(Mode.NEVER)
    val largeText: String? = null,
    @SerialName("large_url")
    @EncodeDefault(Mode.NEVER)
    val largeUrl: String? = null,
    @SerialName("small_image")
    @EncodeDefault(Mode.NEVER)
    val smallImage: String? = null,
    @SerialName("small_text")
    @EncodeDefault(Mode.NEVER)
    val smallText: String? = null,
    @SerialName("small_url")
    @EncodeDefault(Mode.NEVER)
    val smallUrl: String? = null,
    @SerialName("invite_cover_image")
    @EncodeDefault(Mode.NEVER)
    val inviteCoverImage: String? = null
)

@Serializable
data class ActivityTimestamps(
    @EncodeDefault(Mode.NEVER)
    val start: Long? = null,
    @EncodeDefault(Mode.NEVER)
    val end: Long? = null
)

/**
 * @param size current and maximum party size, as `[current, max]`
 */
@Serializable
data class ActivityParty(
    val id: String,
    val size: List<Int>,
    val privacy: ActivityPartyPrivacy = ActivityPartyPrivacy.PRIVATE
) {
    init {
        require(size.size == 2) { "party size must be [current, max]" }
    }
}

@Serializable
data class ActivitySecrets(
    val join: String
)

@Serializable
data class ActivityButton(
    val label: String,
    val url: String
)

internal class ActivityTypeSerializer : EnumIntSerializer<ActivityType>(ActivityType.entries)


@Serializable(with = ActivityTypeSerializer::class)
enum class ActivityType(val value: Int) {
    PLAYING(0),
    STREAMING(1),
    LISTENING(2),
    WATCHING(3),
    CUSTOM_STATUS(4),
    COMPETING(5),
    HANG_STATUS(6)

}

internal class ActivityPartyPrivacySerializer : EnumIntSerializer<ActivityPartyPrivacy>(ActivityPartyPrivacy.entries)

@Serializable(with = ActivityPartyPrivacySerializer::class)
enum class ActivityPartyPrivacy(val value: Int) {
    PRIVATE(0),
    PUBLIC(1)
}

@Serializable
enum class ActivityGamePlatforms(val value: Byte) {
    @SerialName("desktop")
    DESKTOP(0x1),
    @SerialName("xbox")
    XBOX(0X2),
    @SerialName("samsung")
    SAMSUNG(0X4),
    @SerialName("ios")
    IOS(0x8),
    @SerialName("android")
    ANDROID(0x10),
    @SerialName("embedded")
    EMBEDDED(0x20),
    @SerialName("ps4")
    PS4(0x40),
    @SerialName("ps5")
    PS5(0x80.toByte())
}

@Serializable
enum class RpcCommand {
    DISPATCH,
    SET_ACTIVITY
}