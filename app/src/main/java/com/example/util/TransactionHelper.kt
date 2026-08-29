package com.example.util

import com.example.data.entity.ProblemEntity
import com.example.data.entity.TransactionEntity

enum class RefundCategory {
    SOLVER_CANCEL,
    DISPUTE_REFUND,
    SPLIT_REFUND
}

data class RefundMeta(
    val category: RefundCategory,
    val percentage: Double,
    val labelBn: String,
    val labelEn: String,
    val badgeBn: String,
    val badgeEn: String
)

object TransactionHelper {

    fun isDepositTrx(trx: TransactionEntity): Boolean {
        return trx.type.equals("WALLET_DEPOSIT", ignoreCase = true) ||
                trx.type.equals("DEPOSIT", ignoreCase = true) ||
                trx.type.equals("RECHARGE", ignoreCase = true) ||
                trx.type.equals("WALLET_RECHARGE", ignoreCase = true) ||
                trx.id.startsWith("TRX_DEP", ignoreCase = true) ||
                trx.problemTitle.contains("ওয়ালেট রিচার্জ", ignoreCase = true) ||
                trx.problemTitle.contains("টপ আপ", ignoreCase = true) ||
                trx.problemTitle.contains("রিচার্জ", ignoreCase = true)
    }

    fun isRefundTrx(trx: TransactionEntity): Boolean {
        if (isDepositTrx(trx)) return false
        return trx.type.equals("REFUND", ignoreCase = true) ||
                trx.type.equals("DISPUTE_REFUND", ignoreCase = true) ||
                trx.type.equals("SPLIT_REFUND", ignoreCase = true) ||
                trx.id.startsWith("TRX_REFUND", ignoreCase = true) ||
                trx.id.contains("REFUND", ignoreCase = true) ||
                trx.refundType.isNotBlank() ||
                trx.problemTitle.contains("রিফান্ড", ignoreCase = true) ||
                trx.problemTitle.contains("বাতিল", ignoreCase = true) ||
                (trx.commissionAmount == 0.0 && trx.commissionPercent == 0.0 && trx.grossAmount > 0.0 && trx.grossAmount == trx.netAmount && trx.problemId.isNotBlank() && (trx.solverId.isBlank() || trx.solverId == "N/A" || trx.solverId == "প্রযোজ্য নয়"))
    }

    fun isPaymentTrx(trx: TransactionEntity): Boolean {
        return !isDepositTrx(trx) && !isRefundTrx(trx)
    }

    fun getRefundMeta(trx: TransactionEntity, problem: ProblemEntity? = null): RefundMeta {
        val rawRefundType = trx.refundType.trim().uppercase()
        val rawType = trx.type.trim().uppercase()
        val rawId = trx.id.uppercase()
        val title = trx.problemTitle

        val category: RefundCategory
        var pct = trx.refundPercentage

        when {
            rawRefundType == "SPLIT_REFUND" || rawType == "SPLIT_REFUND" || rawId.contains("SPLIT") || title.contains("স্প্লিট", ignoreCase = true) || title.contains("SPLIT", ignoreCase = true) -> {
                category = RefundCategory.SPLIT_REFUND
                if (pct <= 0.0 || pct >= 100.0) {
                    if (problem != null && problem.disputeSplitSolverPercent != null && problem.disputeSplitSolverPercent > 0.0) {
                        pct = (100.0 - problem.disputeSplitSolverPercent).coerceIn(0.0, 100.0)
                    } else {
                        pct = 50.0
                    }
                }
            }
            rawRefundType == "DISPUTE_REFUND" || rawType == "DISPUTE_REFUND" || rawId.contains("DISPUTE") || title.contains("ডিসপিউট", ignoreCase = true) || title.contains("DISPUTE", ignoreCase = true) -> {
                category = RefundCategory.DISPUTE_REFUND
                pct = 100.0
            }
            problem?.disputeResolutionDecision == "SPLIT_SETTLEMENT" || problem?.disputeResolutionDecision == "CUSTOM_SPLIT" -> {
                category = RefundCategory.SPLIT_REFUND
                if (pct <= 0.0 || pct >= 100.0) {
                    val solverPct = problem.disputeSplitSolverPercent ?: 50.0
                    pct = (100.0 - solverPct).coerceIn(0.0, 100.0)
                }
            }
            problem?.disputeResolutionDecision == "REFUND_TO_USER" -> {
                category = RefundCategory.DISPUTE_REFUND
                pct = 100.0
            }
            else -> {
                category = RefundCategory.SOLVER_CANCEL
                pct = 100.0
            }
        }

        val pctInt = pct.toInt()
        val pctBn = DistanceUtil.toBengaliDigits(pctInt.toString())

        return when (category) {
            RefundCategory.SPLIT_REFUND -> {
                RefundMeta(
                    category = category,
                    percentage = pct,
                    labelBn = "স্প্লিট রিফান্ড ($pctBn%)",
                    labelEn = "Split Refund ($pctInt%)",
                    badgeBn = "✂️ স্প্লিট রিফান্ড ($pctBn%)",
                    badgeEn = "✂️ Split Refund ($pctInt%)"
                )
            }
            RefundCategory.DISPUTE_REFUND -> {
                RefundMeta(
                    category = category,
                    percentage = 100.0,
                    labelBn = "ডিসপিউট রিফান্ড",
                    labelEn = "Dispute Refund",
                    badgeBn = "⚖️ ডিসপিউট রিফান্ড (Dispute Refund)",
                    badgeEn = "⚖️ Dispute Refund"
                )
            }
            RefundCategory.SOLVER_CANCEL -> {
                RefundMeta(
                    category = category,
                    percentage = 100.0,
                    labelBn = "রিফান্ড",
                    labelEn = "Refund",
                    badgeBn = "🔄 রিফান্ড (Refund)",
                    badgeEn = "🔄 Refund"
                )
            }
        }
    }

    fun cleanProblemTitle(title: String): String {
        return title
            .replace(Regex("^(রিফান্ড|স্প্লিট রিফান্ড|ডিসপিউট রিফান্ড|Refund|Dispute Refund|Split Refund)\\s*(\\(.*?\\))?\\s*[:\\-–—]?\\s*", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    fun getDisplayTitle(trx: TransactionEntity, problem: ProblemEntity? = null): String {
        val clean = cleanProblemTitle(trx.problemTitle)
        return when {
            isDepositTrx(trx) -> if (clean.isNotBlank()) clean else "ওয়ালেট রিচার্জ (টপ-আপ)"
            isRefundTrx(trx) -> {
                val meta = getRefundMeta(trx, problem)
                if (clean.isNotBlank()) "${meta.labelBn}: $clean" else "${meta.labelBn} লেনদেন"
            }
            else -> if (clean.isNotBlank()) "সমস্যা: $clean" else "সমস্যা সমাধান লেনদেন"
        }
    }
}
