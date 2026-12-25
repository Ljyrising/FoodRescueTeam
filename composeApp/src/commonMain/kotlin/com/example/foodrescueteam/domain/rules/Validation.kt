package com.example.foodrescueteam.domain.rules

/**
 * 输入校验规则。返回 null 表示通过，否则返回字段级错误文案（说明原因与修正方式）。
 */
object Validation {

    const val NAME_MAX_LENGTH = 30
    const val QUANTITY_MAX = 999.0
    const val BARCODE_MIN_LENGTH = 8
    const val BARCODE_MAX_LENGTH = 14
    const val SHELF_LIFE_MAX_DAYS = 3650
    const val MAX_RESCUE_SELECTION = 5
    const val MIN_RESCUE_SELECTION = 1

    fun validateName(raw: String): String? {
        val name = raw.trim()
        return when {
            name.isEmpty() -> "请填写食材名称"
            name.length > NAME_MAX_LENGTH -> "名称不能超过 $NAME_MAX_LENGTH 个字符（当前 ${name.length} 个）"
            else -> null
        }
    }

    fun validateQuantity(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty()) return "请填写数量"
        val value = text.toDoubleOrNull() ?: return "数量必须是数字，例如 1 或 0.5"
        if (value.isNaN() || value.isInfinite()) return "数量必须是数字，例如 1 或 0.5"
        if (value <= 0.0) return "数量必须大于 0"
        if (value > QUANTITY_MAX) return "数量不能超过 999"
        return null
    }

    fun validateBarcode(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty()) return "请输入条码"
        if (text.length !in BARCODE_MIN_LENGTH..BARCODE_MAX_LENGTH || text.any { !it.isDigit() }) {
            return "条码必须是 $BARCODE_MIN_LENGTH 至 $BARCODE_MAX_LENGTH 位数字"
        }
        return null
    }

    /** 可选的到期日校验（编辑表单本身要求必选）。 */
    fun validateExpiry(epochDay: Long?): String? =
        if (epochDay == null) "请选择到期日" else null

    /** 保质期天数必须为正整数（允许为空，表示未填写）。 */
    fun validateShelfLife(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        val value = text.toIntOrNull() ?: return "保质期天数必须是正整数"
        return when {
            value <= 0 -> "保质期天数必须是正整数"
            value > SHELF_LIFE_MAX_DAYS -> "保质期天数不能超过 $SHELF_LIFE_MAX_DAYS 天"
            else -> null
        }
    }

    fun validateThreshold(days: Int): String? =
        if (days in 1..7) null else "临期阈值必须为 1 至 7 天"

    fun validateSelectionCount(count: Int): String? = when {
        count < MIN_RESCUE_SELECTION -> "请至少选择 1 种临期食材"
        count > MAX_RESCUE_SELECTION -> "最多选择 $MAX_RESCUE_SELECTION 种临期食材"
        else -> null
    }
}
