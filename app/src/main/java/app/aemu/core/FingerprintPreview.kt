package app.aemu.core

internal data class FingerprintPreview(val enrolled: Boolean = false, val result: Result = Result.NONE) {
    enum class Action { ENROLL, MATCH, REJECT, CLEAR }
    enum class Result { NONE, ENROLLED, MATCHED, REJECTED, CLEARED }

    fun apply(action: Action): FingerprintPreview = when (action) {
        Action.ENROLL -> FingerprintPreview(true, Result.ENROLLED)
        Action.MATCH -> if (enrolled) copy(result = Result.MATCHED) else this
        Action.REJECT -> if (enrolled) copy(result = Result.REJECTED) else this
        Action.CLEAR -> FingerprintPreview(false, Result.CLEARED)
    }
}
