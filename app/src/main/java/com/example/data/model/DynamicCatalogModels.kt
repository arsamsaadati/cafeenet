package com.example.data.model

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

data class ServiceFormField(
    val key: String,
    val labelFa: String,
    val hintFa: String = "",
    val type: String = "TEXT", // TEXT, NUMBER, NATIONAL_CODE, PLATE, DATE, PHONE, MULTILINE, SELECT, IMAGE, CHECKBOX
    val required: Boolean = false,
    val options: List<String> = emptyList(),
)

data class DynamicCategory(
    val id: String,
    val titleFa: String,
    val shortTitleFa: String,
    val iconKey: String,
    val colorHex: String,
    val subtitleFa: String,
    val sortOrder: Int = 0,
) {
    val accentColor: Color get() = parseHexColor(colorHex, Color(0xFF1668F3))
}

data class DynamicService(
    val id: String,
    val categoryId: String,
    val titleFa: String,
    val shortTitleFa: String,
    val descriptionFa: String,
    val simpleTipFa: String,
    val feeToman: Long,
    val turnaroundFa: String,
    val isRemote: Boolean,
    val isPopular: Boolean,
    val badgeTextFa: String?,
    val accentHex: String,
    val iconKey: String = "",
    val estimatedMinutes: Int = 0,
    val requiredDocs: List<String>,
    val stepsFa: List<String>,
    val formFields: List<ServiceFormField>,
) {
    val accentColor: Color get() = parseHexColor(accentHex, Color(0xFF1668F3))
}

data class FeaturedOffer(
    val id: String,
    val serviceId: String,
    val badgeFa: String,
    val titleFa: String,
    val subtitleFa: String,
    val buttonFa: String,
    val colorHex: String,
    val accentHex: String,
    val imageKey: String,
) {
    val primaryColor: Color get() = parseHexColor(colorHex, Color(0xFF1668F3))
    val accentColor: Color get() = parseHexColor(accentHex, Color(0xFF1FE0A1))
}

data class CatalogPayload(
    val version: Int = 1,
    val updatedAt: String = "",
    val storeNoticeFa: String = "",
    val categories: List<DynamicCategory> = emptyList(),
    val services: List<DynamicService> = emptyList(),
    val featuredOffers: List<FeaturedOffer> = emptyList(),
) {
    fun getServiceById(id: String): DynamicService? = services.find { it.id == id }
    fun getCategoryById(id: String): DynamicCategory? = categories.find { it.id == id }
    fun popularServices(): List<DynamicService> = services.filter { it.isPopular }
    fun remoteCount(): Int = services.count { it.isRemote }

    fun search(query: String, categoryId: String? = null, remoteOnly: Boolean = false): List<DynamicService> {
        val base = services.filter { s ->
            (categoryId.isNullOrBlank() || categoryId == "all" || s.categoryId == categoryId) &&
                (!remoteOnly || s.isRemote)
        }
        val q = query.trim()
        if (q.isEmpty()) return base
        return base.filter { s ->
            val catTitle = getCategoryById(s.categoryId)?.titleFa.orEmpty()
            s.titleFa.contains(q, ignoreCase = true) ||
                s.shortTitleFa.contains(q, ignoreCase = true) ||
                s.descriptionFa.contains(q, ignoreCase = true) ||
                s.simpleTipFa.contains(q, ignoreCase = true) ||
                catTitle.contains(q, ignoreCase = true)
        }
    }
}

fun parseHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        val cleaned = hex.trim()
        Color(android.graphics.Color.parseColor(if (cleaned.startsWith("#")) cleaned else "#$cleaned"))
    } catch (_: Exception) {
        fallback
    }
}

object CatalogJsonParser {
    fun parse(jsonText: String): CatalogPayload {
        val root = JSONObject(jsonText)
        val version = root.optInt("version", 1)
        val updatedAt = root.optString("updatedAt", "")
        val storeNoticeFa = root.optString("storeNoticeFa", "")

        val categoriesArr = root.optJSONArray("categories") ?: JSONArray()
        val categories = buildList {
            for (i in 0 until categoriesArr.length()) {
                val obj = categoriesArr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                if (id.isEmpty()) continue
                add(
                    DynamicCategory(
                        id = id,
                        titleFa = obj.optString("titleFa"),
                        shortTitleFa = obj.optString("shortTitleFa", obj.optString("titleFa")),
                        iconKey = obj.optString("iconKey", "doc"),
                        colorHex = obj.optString("colorHex", "#1668F3"),
                        subtitleFa = obj.optString("subtitleFa", ""),
                        sortOrder = obj.optInt("sortOrder", i + 1),
                    )
                )
            }
        }.sortedBy { it.sortOrder }

        val offersArr = root.optJSONArray("featuredOffers") ?: JSONArray()
        val offers = buildList {
            for (i in 0 until offersArr.length()) {
                val obj = offersArr.optJSONObject(i) ?: continue
                add(
                    FeaturedOffer(
                        id = obj.optString("id", "offer_$i"),
                        serviceId = obj.optString("serviceId", ""),
                        badgeFa = obj.optString("badgeFa", "پیشنهاد ویژه"),
                        titleFa = obj.optString("titleFa", ""),
                        subtitleFa = obj.optString("subtitleFa", ""),
                        buttonFa = obj.optString("buttonFa", "شروع سفارش"),
                        colorHex = obj.optString("colorHex", "#1668F3"),
                        accentHex = obj.optString("accentHex", "#1FE0A1"),
                        imageKey = obj.optString("imageKey", "car"),
                    )
                )
            }
        }

        val servicesArr = root.optJSONArray("services") ?: JSONArray()
        val services = buildList {
            for (i in 0 until servicesArr.length()) {
                val obj = servicesArr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                if (id.isEmpty()) continue
                val docs = obj.optJSONArray("requiredDocs")?.toStringList().orEmpty()
                val steps = obj.optJSONArray("stepsFa")?.toStringList().orEmpty()
                val fieldsArr = obj.optJSONArray("formFields") ?: JSONArray()
                val fields = buildList {
                    for (j in 0 until fieldsArr.length()) {
                        val f = fieldsArr.optJSONObject(j) ?: continue
                        add(
                            ServiceFormField(
                                key = f.optString("key", "field_$j"),
                                labelFa = f.optString("labelFa", ""),
                                hintFa = f.optString("hintFa", ""),
                                type = f.optString("type", "TEXT").uppercase(),
                                required = f.optBoolean("required", false),
                                options = f.optJSONArray("options")?.toStringList().orEmpty(),
                            )
                        )
                    }
                }
                add(
                    DynamicService(
                        id = id,
                        categoryId = obj.optString("categoryId"),
                        titleFa = obj.optString("titleFa"),
                        shortTitleFa = obj.optString("shortTitleFa", obj.optString("titleFa")),
                        descriptionFa = obj.optString("descriptionFa", ""),
                        simpleTipFa = obj.optString("simpleTipFa", obj.optString("descriptionFa", "")),
                        feeToman = obj.optLong("feeToman", 0L).coerceAtLeast(0L),
                        turnaroundFa = obj.optString("turnaroundFa", "۳۰ دقیقه"),
                        isRemote = obj.optBoolean("isRemote", true),
                        isPopular = obj.optBoolean("isPopular", false),
                        badgeTextFa = obj.optString("badgeTextFa").takeIf { it.isNotBlank() && it != "null" },
                        accentHex = obj.optString("accentHex", "#1668F3"),
                        iconKey = obj.optString("iconKey", ""),
                        estimatedMinutes = obj.optInt("estimatedMinutes", 0).coerceAtLeast(0),
                        requiredDocs = docs,
                        stepsFa = steps,
                        formFields = fields,
                    )
                )
            }
        }

        return CatalogPayload(
            version = version,
            updatedAt = updatedAt,
            storeNoticeFa = storeNoticeFa,
            categories = categories,
            services = services,
            featuredOffers = offers,
        )
    }

    private fun JSONArray.toStringList(): List<String> = buildList {
        for (i in 0 until length()) {
            val v = optString(i)
            if (v.isNotBlank()) add(v)
        }
    }
}
