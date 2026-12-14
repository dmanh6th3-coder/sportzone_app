package com.devpro.sportzone

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.model.UserProfile
import com.devpro.sportzone.core.domain.repository.UserRepository
import com.devpro.sportzone.core.domain.usecase.user.GetUserProfileUseCase
import com.devpro.sportzone.core.domain.usecase.user.UpdateUserAddressUseCase
import com.devpro.sportzone.core.domain.usecase.user.UpdateUserProfileUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserProfileUseCaseTest {

    private val fakeUserRepository = object : UserRepository {
        var savedAddress = ""
        var savedProfile: UserProfile? = null

        override fun getUserProfile(uid: String): Flow<Resource<UserProfile>> {
            return flowOf(
                Resource.Success(
                    UserProfile(
                        uid = uid,
                        name = "Nguyen Van A",
                        email = "a@gmail.com",
                        phone = "0987654321",
                        address = savedAddress.ifEmpty { "123 Le Loi, Q1" }
                    )
                )
            )
        }

        override suspend fun updateUserProfile(
            uid: String,
            name: String,
            phone: String,
            dob: String,
            address: String
        ): Resource<Unit> {
            savedProfile = UserProfile(uid = uid, name = name, phone = phone, dateOfBirth = dob, address = address)
            return Resource.Success(Unit)
        }

        override suspend fun updateUserAddress(uid: String, address: String): Resource<Unit> {
            savedAddress = address
            return Resource.Success(Unit)
        }

        override suspend fun updateUserAvatar(uid: String, avatarUrl: String): Resource<Unit> {
            return Resource.Success(Unit)
        }
    }

    @Test
    fun getUserProfileUseCase_returnsProfileSuccessfully() = runBlocking {
        val useCase = GetUserProfileUseCase(fakeUserRepository)
        val result = useCase("test_uid").first()

        assertTrue(result is Resource.Success)
        assertEquals("Nguyen Van A", (result as Resource.Success).data?.name)
        assertEquals("0987654321", result.data?.phone)
    }

    @Test
    fun updateUserAddressUseCase_updatesAddressSuccessfully() = runBlocking {
        val useCase = UpdateUserAddressUseCase(fakeUserRepository)
        val result = useCase("test_uid", "456 Tran Hung Dao, Q5")

        assertTrue(result is Resource.Success)
        assertEquals("456 Tran Hung Dao, Q5", fakeUserRepository.savedAddress)
    }

    @Test
    fun updateUserProfileUseCase_updatesProfileFields() = runBlocking {
        val useCase = UpdateUserProfileUseCase(fakeUserRepository)
        val result = useCase("test_uid", "Tran B", "0123456789", "01/01/2000", "789 Nguyen Hue")

        assertTrue(result is Resource.Success)
        assertEquals("Tran B", fakeUserRepository.savedProfile?.name)
        assertEquals("0123456789", fakeUserRepository.savedProfile?.phone)
    }
}

