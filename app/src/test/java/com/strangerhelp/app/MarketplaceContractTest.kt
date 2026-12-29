package com.strangerhelp.app

import com.google.gson.reflect.TypeToken
import com.strangerhelp.app.data.api.GsonFactory
import com.strangerhelp.app.data.model.Task
import com.strangerhelp.app.data.model.UserResponse
import com.strangerhelp.app.data.model.sanitized
import com.strangerhelp.app.data.repository.DEFAULT_SEED_TASKS
import org.junit.Assert.*
import org.junit.Test

class MarketplaceContractTest {
    private val gson = GsonFactory.createLenientGson()

    @Test fun backendTasksHandleNullableFieldsAndNumericFlags() {
        val json = """[{"_id":"task-1","title":"Document drop-off","budget":250,
            "deadline":null,"city":null,"posterName":"Anonymous","posterVerified":0,
            "trackingActive":0,"attachments":[],"claimRequests":null,"claimedUsers":null}]"""
        val tasks: List<Task> = gson.fromJson(json, object : TypeToken<List<Task>>() {}.type)
        val task = tasks.single().sanitized()
        assertEquals("task-1", task._id)
        assertEquals("", task.city)
        assertFalse(task.posterVerified)
        assertEquals(emptyList<String>(), task.attachments)
        assertEquals("Anonymous", task.posterName)
    }

    @Test fun backendSessionEnvelopeIsCompatible() {
        val result = gson.fromJson("""{"user":{"id":"u-1","name":"Neighbour","verified":1,"email_verified":1}}""", UserResponse::class.java)
        assertEquals("u-1", result.user?.id)
        assertEquals(1, result.user?.emailVerified)
        assertNull(gson.fromJson("""{"user":null}""", UserResponse::class.java).user)
    }

    @Test fun listAdapterHandlesBooleanEntriesWithoutCrashing() {
        val type = object : TypeToken<List<String>>() {}.type
        val list: List<String> = gson.fromJson("""[true,12,"photo.jpg",null]""", type)
        assertEquals(listOf("true", "12", "photo.jpg"), list)
    }

    @Test fun marketplaceDoesNotInventLiveListings() {
        assertTrue(DEFAULT_SEED_TASKS.isEmpty())
    }
}
