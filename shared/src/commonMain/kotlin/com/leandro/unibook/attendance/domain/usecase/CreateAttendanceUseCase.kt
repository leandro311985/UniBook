package com.leandro.unibook.attendance.domain.usecase

import com.leandro.unibook.attendance.domain.model.AttendanceParams
import com.leandro.unibook.attendance.domain.model.AttendanceResult
import com.leandro.unibook.attendance.domain.repository.AttendanceRepository

class CreateAttendanceUseCase(
    private val repository: AttendanceRepository
) {
    suspend operator fun invoke(params: AttendanceParams): AttendanceResult {
        if (params.nome.isBlank()) {
            return AttendanceResult.Error("Informe o nome.")
        }
        return repository.create(params)
    }
}
