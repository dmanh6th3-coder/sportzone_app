package com.devpro.sportzone.core.data.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.repository.BannerRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class BannerRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : BannerRepository {

    override fun getHomeBanner(): Flow<Resource<String?>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("config")
            .document("banner")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    trySend(Resource.Error(e.message ?: "Lỗi tải banner"))
                    return@addSnapshotListener
                }
                val bannerUrl = snapshot?.getString("imageUrl")
                trySend(Resource.Success(bannerUrl))
            }

        awaitClose { listener.remove() }
    }
}

