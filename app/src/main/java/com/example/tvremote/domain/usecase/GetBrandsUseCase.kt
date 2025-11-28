package com.example.tvremote.domain.usecase

import com.example.tvremote.domain.model.TvBrand
import com.example.tvremote.domain.repository.IrCodeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBrandsUseCase @Inject constructor(
    private val irCodeRepository: IrCodeRepository
) {
    operator fun invoke(): Flow<List<TvBrand>> = irCodeRepository.getAllBrands()
}
