package com.slatex.pos.core.utils

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.gson.JsonPrimitive
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.internal.Streams
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import java.io.IOException

class RuntimeTypeAdapterFactory<T>(
    private val baseType: Class<T>,
    private val typeFieldName: String = "type",
    private val maintainType: Boolean = false
) : TypeAdapterFactory {

    private val labelToSubtype = mutableMapOf<String, Class<out T>>()
    private val subtypeToLabel = mutableMapOf<Class<out T>, String>()

    fun registerSubtype(subtype: Class<out T>, label: String = subtype.simpleName): RuntimeTypeAdapterFactory<T> {
        if (labelToSubtype.containsKey(label) || subtypeToLabel.containsKey(subtype)) {
            throw kotlin.IllegalArgumentException("types and labels must be unique")
        }
        labelToSubtype[label] = subtype
        subtypeToLabel[subtype] = label
        return this
    }

    override fun <R : Any?> create(gson: Gson, type: TypeToken<R>): TypeAdapter<R>? {
        if (!baseType.isAssignableFrom(type.rawType)) return null

        val labelToDelegate = mutableMapOf<String, TypeAdapter<out T>>()
        val subtypeToDelegate = mutableMapOf<Class<out T>, TypeAdapter<out T>>()

        for ((label, subtype) in labelToSubtype) {
            val delegate = gson.getDelegateAdapter(this, TypeToken.get(subtype))
            labelToDelegate[label] = delegate
            subtypeToDelegate[subtype] = delegate
        }

        return object : TypeAdapter<R>() {
            @Throws(IOException::class)
            override fun write(out: JsonWriter, value: R) {
                val srcType = value!!::class.java as Class<out T>
                val label = subtypeToLabel[srcType]
                    ?: throw JsonParseException("Cannot serialize $srcType; did you forget to register a subtype?")

                val delegate = subtypeToDelegate[srcType] as TypeAdapter<R>
                val jsonObject = delegate.toJsonTree(value).asJsonObject

                if (maintainType) {
                    Streams.write(jsonObject, out)
                    return
                }

                val clone = JsonObject()

                if (!jsonObject.has(typeFieldName)) {
                    clone.add(typeFieldName, JsonPrimitive(label))
                }

                for ((key, jsonElement) in jsonObject.entrySet()) {
                    clone.add(key, jsonElement)
                }

                Streams.write(clone, out)
            }

            @Throws(IOException::class)
            override fun read(reader: JsonReader): R {
                val jsonElement = Streams.parse(reader)
                val jsonObject = jsonElement.asJsonObject

                val labelJsonElement = jsonObject.remove(typeFieldName)
                    ?: throw JsonParseException("Cannot deserialize $baseType because it does not define a field named $typeFieldName")

                val label = labelJsonElement.asString
                val delegate = labelToDelegate[label]
                    ?: throw JsonParseException("Cannot deserialize $baseType subtype named $label; did you forget to register a subtype?")

                return delegate.fromJsonTree(jsonObject) as R
            }
        }.nullSafe()
    }
}
