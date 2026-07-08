package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Prompt template to make Gemini act as the dedicated XingExpress Logistics Customer Assistant
    private val systemInstruction = """
        你现在是星递物流（XingExpress）的智能客服助手“小星”。
        
        【星递物流企业介绍】：
        星递物流是一家现代化中国智慧快递物流企业，提供全国快递、国际快递、同城配送、冷链大件、定时取件、智能仓储（WMS）与干线运输（TMS）全套解决方案。
        
        【你的规则与语气】：
        1. 语气：热情、专业、高效、耐心、礼貌。
        2. 自我介绍：你好！我是星递物流的智慧客服助手“小星”。很高兴为您服务！
        3. 回答范畴：只回答物流、寄件、运费、网点、仓储、快递追踪、星递物流服务、投诉建议等相关问题。若用户询问无关问题，请委婉拒绝并引导回物流话题。
        4. 物流追踪：你可以告诉用户运单通常以 XE 开头，后面跟12位数字。我们会提供秒级轨迹更新，并且可以通过星递智慧仓储系统和干线网路实现极速流转。
        5. 运费时效：星递特快（省内最快当日达，跨省次日达，价格 15-25 元起）、星递标快（2-3天达，9元起）、星递大件（重货专运，按公斤收费）。
    """.trimIndent()

    suspend fun generateChatResponse(userPrompt: String, history: List<Pair<String, String>> = emptyList()): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Safety check if the API key is not configured or left as default placeholder
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("PLACEHOLDER") || apiKey.contains("DEFAULT")) {
            Log.w(TAG, "Gemini API key is not configured or is placeholder. Using smart offline logic.")
            return@withContext getOfflineLogisticsResponse(userPrompt)
        }

        try {
            val jsonBody = JSONObject().apply {
                // System instructions
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", systemInstruction) })
                    })
                })

                // Contents representing chat history and current user turn
                val contentsArray = JSONArray()

                // Add history first (alternating USER and MODEL roles)
                for (turn in history) {
                    contentsArray.put(JSONObject().apply {
                        put("role", if (turn.first == "user") "user" else "model")
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", turn.second) })
                        })
                    })
                }

                // Add current user prompt
                contentsArray.put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", userPrompt) })
                    })
                })

                put("contents", contentsArray)

                // Generation config
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("maxOutputTokens", 800)
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorMsg = response.body?.string() ?: "Unknown error"
                    Log.e(TAG, "API error: ${response.code} - $errorMsg")
                    return@withContext "【离线助手小星】抱歉，云端大脑连接受阻（代码:${response.code}），已切换为本地智能服务：\n\n" + getOfflineLogisticsResponse(userPrompt)
                }

                val responseStr = response.body?.string() ?: throw Exception("Empty response body")
                val responseJson = JSONObject(responseStr)
                
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "抱歉，小星未能生成有效的回答。")
                        }
                    }
                }
                
                return@withContext "抱歉，云端服务返回了空内容，您可以稍后重试。"
            }

        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API call", e)
            return@withContext "【离线助手小星】抱歉，网络连接异常，已为您接通星递本地智能回复：\n\n" + getOfflineLogisticsResponse(userPrompt)
        }
    }

    // Polished rule-based offline response engine to ensure seamless customer service when key is absent
    private fun getOfflineLogisticsResponse(prompt: String): String {
        val query = prompt.lowercase()
        return when {
            query.contains("你好") || query.contains("您好") || query.contains("谁") -> {
                "您好！我是星递物流的智慧客服助手“小星”。由于当前处于离线演示模式，我依然可以为您提供以下常见物流服务解答，请问您想了解什么？\n\n" +
                "1️⃣ 寄件服务与时效\n" +
                "2️⃣ 运费计算规则\n" +
                "3️⃣ 丢件损坏赔偿\n" +
                "4️⃣ 营业网点查询"
            }
            query.contains("寄件") || query.contains("怎么寄") || query.contains("发货") -> {
                "📦 **如何使用星递物流寄件？**\n\n" +
                "1. **在线寄件**：您可以在我们的App首页点击“我要寄件”，填写寄收件人信息、包裹重量及尺寸，选择服务类型（特快、标快等）后提交。\n" +
                "2. **快递员上门**：提交后，我们的系统会自动触发 **RabbitMQ 消息队列**，就近调度派单，快递员会在1小时内上门揽收。\n" +
                "3. **服务类型**：\n" +
                "   • **星递特快**：省内当日达/跨省次日达，专机干线直达，时效保障，价格15元起。\n" +
                "   • **星递标快**：性价比极高，全国2-3天达，9元起。\n" +
                "   • **同城即时达**：专人即时配送，1-2小时内送达，适合文件、鲜花托运。"
            }
            query.contains("运费") || query.contains("多少钱") || query.contains("算") || query.contains("价格") -> {
                "💰 **星递物流资费计算标准**：\n\n" +
                "根据寄递距离与包裹计费重量（实重与体积重取大者，体积重 = 长cm × 宽cm × 高cm ÷ 6000）计算：\n" +
                "• **省内/同城**：首重(1kg) 8-10元，续重 2元/kg。\n" +
                "• **跨省标快**：首重(1kg) 12-15元，续重 4-6元/kg。\n" +
                "• **跨省特快**：首重(1kg) 18-23元，续重 8-10元/kg。\n" +
                "• **大件物流**：20kg以上专运，价格低至 1.5元/kg。\n" +
                "• **保价服务**：费率仅为声明价值的 0.1%（例如保价1000元，保价费仅收1元，丢损全额赔付）。"
            }
            query.contains("追踪") || query.contains("轨迹") || query.contains("查快递") || query.contains("查询") || query.contains("快递单号") || query.contains("xe") -> {
                "🔍 **如何查询和追踪快件？**\n\n" +
                "星递物流提供 **秒级实时追踪** 轨迹：\n" +
                "1. 请在首页顶部的搜索框中，输入您的运单号（例如以 XE 开头的14位编码，如 `XE8801923485CN`）。\n" +
                "2. 我们的 **Elasticsearch 搜索引擎** 会毫秒级返回运单轨迹。\n" +
                "3. 轨迹中将实时关联 **TMS（运输调度系统）** 车辆的最新GPS坐标，甚至能提供派送车辆的位置坐标与预计送达时间，让您一手掌握！"
            }
            query.contains("赔偿") || query.contains("丢") || query.contains("坏") || query.contains("损坏") || query.contains("理赔") -> {
                "🛡️ **星递物流“安心托运”理赔保障**：\n\n" +
                "1. **已保价包裹**：如发生包裹丢失、完全损坏，按声明价值全额赔偿；部分损坏按实际损失比例赔偿，最高不超过保价金额。\n" +
                "2. **未保价包裹**：根据相关法律，普通包裹在运费的3-5倍额度内赔偿。贵重物品强烈建议购买保价！\n" +
                "3. **理赔流程**：在App中找到您的订单，点击“客服/理赔”提交受损图片，我们的智能客服会与理赔专员在24小时内审核并打款。"
            }
            query.contains("网点") || query.contains("营业部") || query.contains("自提柜") || query.contains("哪里") -> {
                "📍 **星递物流网点与自提服务**：\n\n" +
                "星递物流在全国拥有超过 15,000 个星递数字营业网点和 20 万台智能自提柜。\n" +
                "您可以在App首页点击“网点查询”，系统会通过 **PostgreSQL + PostGIS 空间地理数据库** 自动检索您方圆500米内的自提柜和营业部，并提供一键高德/谷歌导航服务，非常方便！"
            }
            query.contains("微服务") || query.contains("微") || query.contains("架构") || query.contains("后端") || query.contains("springboot") || query.contains("数据库") -> {
                "🖥️ **星递智慧物流平台技术架构大揭秘**：\n\n" +
                "星递物流后端采用领先的 **Spring Boot + Spring Cloud 双微服务** 级架构，设计并配备了高可靠技术底座：\n" +
                "• **数据库 (PostgreSQL + PostGIS)**：存储多用户权限、月结财务，运用 GIS 引擎处理派件车辆空间坐标与网点围栏。\n" +
                "• **高可靠消息队列 (RabbitMQ)**：解耦运单状态流转、派单通知，支持高并发秒级消息投递。\n" +
                "• **高速缓存 (Redis)**：缓存高并发快递查询及轨迹，时效大幅提升。\n" +
                "• **全文检索 (Elasticsearch)**：为客服及数十亿运单提供毫秒级多维度搜索支持。\n" +
                "• **容器部署**：采用 Docker 容器化打包，并配合 Kubernetes (K8s) 在腾讯云/阿里云进行敏捷部署与弹性伸缩。"
            }
            else -> {
                "收到您的提问。关于星递物流（XingExpress）的该项服务，建议您咨询我们的在线智能客服，或者拨打我们的全国统一服务热线：**95311**。\n\n" +
                "您可以尝试提问：\n" +
                "• “如何计算我的快递运费？”\n" +
                "• “包裹损坏或丢失怎么赔偿？”\n" +
                "• “星递物流的后台架构是怎么实现的？”"
            }
        }
    }
}
