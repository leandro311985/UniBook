package com.leandro.unibook.attendance.domain.usecase

import com.leandro.unibook.attendance.domain.model.AttendanceParams
import com.leandro.unibook.attendance.domain.model.AttendanceResult
import com.leandro.unibook.attendance.domain.repository.AttendanceRepository

class UpdateAttendanceUseCase(
    private val repository: AttendanceRepository
) {
    suspend operator fun invoke(id: String, params: AttendanceParams): AttendanceResult {
        if (params.nome.isBlank()) {
            return AttendanceResult.Error("Informe o nome.")
        }
        return repository.update(id, params)
    }
}
