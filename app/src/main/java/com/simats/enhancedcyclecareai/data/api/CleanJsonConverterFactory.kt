package com.simats.enhancedcyclecareai.data.api

import com.google.gson.Gson
import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.reflect.Type

/**
 * Custom Retrofit Converter Factory that cleans and sanitizes raw JSON responses
 * before passing them to Gson.
 *
 * Resolves "JSON document was not fully consumed" by trimming extraneous characters
 * (such as trailing backticks, formatting tags, or stray whitespace) outside the valid
 * JSON boundaries while maintaining full type safety and error reporting.
 */
class CleanJsonConverterFactory(
    private val gson: Gson,
    private val delegateFactory: GsonConverterFactory = GsonConverterFactory.create(gson)
) : Converter.Factory() {

    override fun responseBodyConverter(
        type: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit
    ): Converter<ResponseBody, *> {
        val adapter = gson.getAdapter(TypeToken.get(type))
        return CleanJsonResponseBodyConverter(adapter)
    }

    override fun requestBodyConverter(
        type: Type,
        parameterAnnotations: Array<out Annotation>,
        methodAnnotations: Array<out Annotation>,
        retrofit: Retrofit
    ): Converter<*, RequestBody>? {
        return delegateFactory.requestBodyConverter(type, parameterAnnotations, methodAnnotations, retrofit)
    }

    companion object {
        fun create(gson: Gson = Gson()): CleanJsonConverterFactory = CleanJsonConverterFactory(gson)
    }
}

class CleanJsonResponseBodyConverter<T>(
    private val adapter: TypeAdapter<T>
) : Converter<ResponseBody, T> {

    override fun convert(value: ResponseBody): T {
        val raw = value.string().trim()
        val start = raw.indexOfFirst { it == '{' || it == '[' }
        val end = raw.lastIndexOfAny(charArrayOf('}', ']'))

        val cleanJson = if (start != -1 && end != -1 && end >= start) {
            raw.substring(start, end + 1)
        } else {
            raw
        }

        return adapter.fromJson(cleanJson)
    }
}
