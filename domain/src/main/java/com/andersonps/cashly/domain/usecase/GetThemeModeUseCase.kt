package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetThemeModeUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    operator fun invoke(): Flow<String> = repository.getThemeMode()
}
