package night.milkyway.antisocialcord.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.ClassDiscriminatorMode
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalSerializationApi::class)
class RpcPayloadTest {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        classDiscriminatorMode = ClassDiscriminatorMode.NONE
    }

    @Test
    fun encodesFullActivityWireFormat() {
        val activity = Activity(
            name = "Game",
            activityType = ActivityType.PLAYING,
            statusDisplayType = StatusDisplayType.DETAILS,
            timestamps = ActivityTimestamps(start = 1_700_000_000_000, end = 1_700_000_100_000),
            assets = ActivityAssets(largeImage = "large", inviteCoverImage = "cover"),
            party = ActivityParty(id = "party", size = listOf(2, 5)),
            secrets = ActivitySecrets(join = "secret"),
            parentApplicationId = 99,
            supportedPlatforms = listOf(ActivityGamePlatforms.DESKTOP, ActivityGamePlatforms.ANDROID),
            buttons = listOf(ActivityButton("Website", "https://example.com"))
        )

        val encoded = json.encodeToString(
            RpcPayload.serializer(),
            RpcPayload(
                command = RpcCommand.SET_ACTIVITY,
                args = ActivityArguments(pid = 7, activity = activity)
            )
        )

        assertTrue(encoded, encoded.contains("\"pid\":7"))
        assertTrue(encoded, encoded.contains("\"type\":0"))
        assertTrue(encoded, encoded.contains("\"status_display_type\":2"))
        assertTrue(
            encoded,
            encoded.contains("\"timestamps\":{\"start\":1700000000000,\"end\":1700000100000}")
        )
        assertTrue(encoded, encoded.contains("\"assets\":{\"large_image\":\"large\",\"invite_cover_image\":\"cover\"}"))
        assertTrue(encoded, encoded.contains("\"party\":{\"id\":\"party\",\"size\":[2,5],\"privacy\":0}"))
        assertTrue(encoded, encoded.contains("\"secrets\":{\"join\":\"secret\"}"))
        assertTrue(encoded, encoded.contains("\"parent_application_id\":99"))
        assertTrue(encoded, encoded.contains("\"supported_platforms\":[\"desktop\",\"android\"]"))
        assertTrue(encoded, encoded.contains("\"buttons\":[{\"label\":\"Website\",\"url\":\"https://example.com\"}]"))
    }

    @Test
    fun encodesNullActivityWhenClearing() {
        val encoded = json.encodeToString(
            RpcPayload.serializer(),
            RpcPayload(
                command = RpcCommand.SET_ACTIVITY,
                args = ActivityArguments(pid = 1, activity = null)
            )
        )

        assertTrue(encoded, encoded.contains("\"args\":{\"pid\":1,\"activity\":null}"))
    }

    @Test
    fun normalizesSecondTimestampsToMilliseconds() {
        val encoded = json.encodeToString(
            RpcPayload.serializer(),
            RpcPayload(
                command = RpcCommand.SET_ACTIVITY,
                args = ActivityArguments(
                    pid = 1,
                    activity = Activity(
                        name = "Game",
                        activityType = ActivityType.PLAYING,
                        timestamps = ActivityTimestamps(start = 1_700_000_000, end = 1_700_000_100)
                    )
                )
            )
        )

        assertTrue(encoded, encoded.contains("\"start\":1700000000000"))
        assertTrue(encoded, encoded.contains("\"end\":1700000100000"))
    }

    @Test
    fun leavesMillisecondTimestampsAlone() {
        val encoded = json.encodeToString(
            RpcPayload.serializer(),
            RpcPayload(
                command = RpcCommand.SET_ACTIVITY,
                args = ActivityArguments(
                    pid = 1,
                    activity = Activity(
                        name = "Game",
                        activityType = ActivityType.PLAYING,
                        timestamps = ActivityTimestamps(start = 1_700_000_000_000)
                    )
                )
            )
        )

        assertTrue(encoded, encoded.contains("\"start\":1700000000000"))
    }

    @Test
    fun decodesErrorFrame() {
        val decoded = json.decodeFromString(
            RpcPayload.serializer(),
            """{"cmd":"SET_ACTIVITY","evt":"ERROR","nonce":"n","data":{"code":4000,"message":"bad"}}"""
        )

        assertEquals(RpcCommand.SET_ACTIVITY, decoded.command)
        assertEquals(RpcEvent.ERROR, decoded.event)
        assertEquals("n", decoded.nonce)
        assertEquals(4000, decoded.data?.code)
        assertEquals("bad", decoded.data?.message)
    }

    @Test
    fun omitsUnsetActivityFields() {
        val encoded = json.encodeToString(
            RpcPayload.serializer(),
            RpcPayload(
                command = RpcCommand.SET_ACTIVITY,
                args = ActivityArguments(
                    pid = 1,
                    activity = Activity(name = "Game", activityType = ActivityType.PLAYING)
                )
            )
        )

        assertFalse(encoded, encoded.contains("timestamps"))
        assertFalse(encoded, encoded.contains("assets"))
        assertFalse(encoded, encoded.contains("party"))
        assertFalse(encoded, encoded.contains("secrets"))
        assertFalse(encoded, encoded.contains("supported_platforms"))
        assertFalse(encoded, encoded.contains("buttons"))
    }
}
