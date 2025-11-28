package com.example.tvremote.data.repository

import android.content.Context
import com.example.tvremote.domain.model.IrCode
import com.example.tvremote.domain.model.IrCodeSet
import com.example.tvremote.domain.model.RemoteButton
import com.example.tvremote.domain.model.TvBrand
import com.example.tvremote.domain.model.TvBrands
import com.example.tvremote.domain.repository.IrCodeRepository
import com.google.gson.Gson
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IrCodeRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) : IrCodeRepository {

    private val codeCache = mutableMapOf<String, List<IrCodeSet>>()

    override suspend fun getCodeSetsForBrand(brandId: String): List<IrCodeSet> {
        return codeCache.getOrPut(brandId) {
            loadCodeSetsFromAssets(brandId)
        }
    }

    override suspend fun getCodeSet(brandId: String, codeSetId: String): IrCodeSet? {
        return getCodeSetsForBrand(brandId).find { it.codeSetId == codeSetId }
    }

    override suspend fun getCode(
        brandId: String,
        codeSetId: String,
        button: RemoteButton
    ): IrCode? {
        val codeSet = getCodeSet(brandId, codeSetId) ?: return null
        return codeSet.codes[button]
    }

    override fun getAllBrands(): Flow<List<TvBrand>> = flow {
        emit(TvBrands.ALL)
    }

    private suspend fun loadCodeSetsFromAssets(brandId: String): List<IrCodeSet> =
        withContext(Dispatchers.IO) {
            try {
                val fileName = "ir_codes/$brandId.json"
                val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
                parseIrCodeJson(jsonString)
            } catch (e: Exception) {
                emptyList()
            }
        }

    private fun parseIrCodeJson(jsonString: String): List<IrCodeSet> {
        val result = mutableListOf<IrCodeSet>()

        try {
            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java)
            val brandId = jsonObject.get("brand").asString
            val brandName = jsonObject.get("brandName").asString
            val codeSets = jsonObject.getAsJsonArray("codeSets")

            for (codeSetElement in codeSets) {
                val codeSetObj = codeSetElement.asJsonObject
                val codeSetId = codeSetObj.get("id").asString
                val codeSetName = codeSetObj.get("name").asString
                val frequency = codeSetObj.get("frequency").asInt
                val codesObj = codeSetObj.getAsJsonObject("codes")

                val codes = mutableMapOf<RemoteButton, IrCode>()

                for ((buttonName, patternElement) in codesObj.entrySet()) {
                    val button = try {
                        RemoteButton.valueOf(buttonName)
                    } catch (e: IllegalArgumentException) {
                        continue
                    }

                    val pattern = patternElement.asJsonArray.map { it.asInt }.toIntArray()

                    codes[button] = IrCode(
                        button = button,
                        frequency = frequency,
                        pattern = pattern
                    )
                }

                result.add(
                    IrCodeSet(
                        brandId = brandId,
                        brandName = brandName,
                        codeSetId = codeSetId,
                        codeSetName = codeSetName,
                        codes = codes
                    )
                )
            }
        } catch (e: Exception) {
            // Return empty list on parse error
        }

        return result
    }
}
