package com.example.tvremote.domain.repository

import com.example.tvremote.domain.model.IrCode
import com.example.tvremote.domain.model.IrCodeSet
import com.example.tvremote.domain.model.RemoteButton
import com.example.tvremote.domain.model.TvBrand
import kotlinx.coroutines.flow.Flow

interface IrCodeRepository {
    suspend fun getCodeSetsForBrand(brandId: String): List<IrCodeSet>
    suspend fun getCodeSet(brandId: String, codeSetId: String): IrCodeSet?
    suspend fun getCode(brandId: String, codeSetId: String, button: RemoteButton): IrCode?
    fun getAllBrands(): Flow<List<TvBrand>>
}
